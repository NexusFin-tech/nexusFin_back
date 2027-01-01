-- 개발용 샘플 데이터. V2__create_loan_tables.sql 을 적용한 뒤 한 번만 실행한다. (마이그레이션이 아니다)
-- 모두 가상의 인물이다. 이메일이 sample 로 시작하는 고객과 그 하위 데이터가 샘플이다.
-- 계약상태, 거래유형처럼 코드가 정해지지 않은 값은 임시다. (계약상태 01 정상 / 02 연체, 거래유형 01 실행 / 02 상환)
DECLARE
    v_emp    users.no%TYPE;
    v_cust1  cust_info.no%TYPE;
    v_cust2  cust_info.no%TYPE;
    v_cust3  cust_info.no%TYPE;
    v_cust4  cust_info.no%TYPE;
    v_cust5  cust_info.no%TYPE;
    v_loan1  loan_info.no%TYPE;
    v_loan2  loan_info.no%TYPE;
    v_loan3  loan_info.no%TYPE;
    v_app    loan_info_app.loan_info_app_no%TYPE;

    PROCEDURE add_doc(p_app NUMBER, p_type VARCHAR2, p_name VARCHAR2, p_date DATE) IS
    BEGIN
        INSERT INTO loan_info_app_doc (loan_info_app_no, doc_type_cd, doc_nm, file_path, submit_dt, chk_stat_cd, save_id)
        VALUES (p_app, p_type, p_name, '/sample/' || p_app || '/' || p_type || '.pdf', p_date, '01', v_emp);
    END;

    -- 이자는 잔액 * 금리 * 일수 / 365, 원 미만 버림
    PROCEDURE add_trade(p_loan NUMBER, p_seq NUMBER, p_type VARCHAR2, p_date DATE, p_from DATE,
                        p_interest NUMBER, p_principal NUMBER, p_balance NUMBER) IS
    BEGIN
        INSERT INTO loan_info_trade (loan_info_no, trade_seq, trade_type, trade_date, trade_money, account_number,
            cost_money, charge_money, value_date, repay_seq, int_start_date, int_end_date, overdue_int_money,
            normal_int_money, principal_money, after_balance, after_unpaid_int, after_unpaid_overdue_int,
            after_unpaid_cost, trade_status, save_id)
        VALUES (p_loan, p_seq, p_type, p_date,
            CASE p_type WHEN '01' THEN p_balance ELSE p_interest + p_principal END, '000-0000-000' || p_loan,
            0, CASE p_type WHEN '01' THEN 0 ELSE p_interest + p_principal END, p_date,
            CASE p_type WHEN '01' THEN NULL ELSE p_seq - 1 END, p_from,
            CASE p_type WHEN '01' THEN NULL ELSE p_date END, 0, p_interest, p_principal, p_balance, 0, 0, 0, '01', v_emp);
    END;
BEGIN
    SELECT MIN(no) INTO v_emp FROM users WHERE login_id = 'admin';

    -- 고객
    INSERT INTO cust_info (name, phone, birth_date, email, zipcode, addr1, addr2, status, save_id)
    VALUES ('김샘플', '01000000001', DATE '1988-03-15', 'sample1@example.com', '04524', '서울 중구 세종대로 110', '101호', '01', v_emp)
    RETURNING no INTO v_cust1;
    INSERT INTO cust_info (name, phone, birth_date, email, zipcode, addr1, addr2, status, save_id)
    VALUES ('이샘플', '01000000002', DATE '1979-11-02', 'sample2@example.com', '04524', '서울 중구 세종대로 110', '202호', '01', v_emp)
    RETURNING no INTO v_cust2;
    INSERT INTO cust_info (name, phone, birth_date, email, zipcode, addr1, addr2, status, save_id)
    VALUES ('박샘플', '01000000003', DATE '1992-07-21', 'sample3@example.com', '04524', '서울 중구 세종대로 110', '303호', '01', v_emp)
    RETURNING no INTO v_cust3;
    INSERT INTO cust_info (name, phone, birth_date, email, zipcode, addr1, addr2, status, save_id)
    VALUES ('최샘플', '01000000004', DATE '1995-01-30', 'sample4@example.com', '04524', '서울 중구 세종대로 110', '404호', '01', v_emp)
    RETURNING no INTO v_cust4;
    INSERT INTO cust_info (name, phone, birth_date, email, zipcode, addr1, addr2, status, save_id)
    VALUES ('정샘플', '01000000005', DATE '1999-09-09', 'sample5@example.com', '04524', '서울 중구 세종대로 110', '505호', '01', v_emp)
    RETURNING no INTO v_cust5;

    -- 계약
    INSERT INTO loan_info (cust_info_no, loan_amount, balance, rate, overdue_rate, loan_term, repay_method, repay_day,
        contract_date, start_date, end_date, bank_code, account_no, status, save_id)
    VALUES (v_cust1, 12000000, 9000000, 6.000, 9.000, 12, '원금균등', '15',
        DATE '2026-09-14', DATE '2026-09-15', DATE '2027-09-15', '004', '000-0000-0001', '01', v_emp)
    RETURNING no INTO v_loan1;
    INSERT INTO loan_info (cust_info_no, loan_amount, balance, rate, overdue_rate, loan_term, repay_method, repay_day,
        contract_date, start_date, end_date, bank_code, account_no, status, save_id)
    VALUES (v_cust2, 50000000, 50000000, 4.500, 7.500, 36, '만기일시', '20',
        DATE '2026-10-19', DATE '2026-10-20', DATE '2029-10-20', '088', '000-0000-0002', '01', v_emp)
    RETURNING no INTO v_loan2;
    INSERT INTO loan_info (cust_info_no, loan_amount, balance, rate, overdue_rate, loan_term, repay_method, repay_day,
        contract_date, start_date, end_date, bank_code, account_no, status, save_id)
    VALUES (v_cust3, 10000000, 10000000, 12.000, 15.000, 12, '만기일시', '10',
        DATE '2025-12-09', DATE '2025-12-10', DATE '2026-12-10', '020', '000-0000-0003', '02', v_emp)
    RETURNING no INTO v_loan3;

    -- 신청 1: 신용대출, 계약전환
    INSERT INTO loan_info_app (cust_info_no, loan_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm,
        hope_repay_mthd_cd, hope_repay_day, grace_term_mm, loan_purp_dtl, dpst_bank_cd, dpst_acct_no, cmpy_nm,
        join_cmpy_dt, annl_incm_amt, exist_loan_cnt, exist_loan_bal, annl_exist_repay_amt, cr_score, cr_inq_dt,
        dsr, dti, coll_yn, app_stat_cd, scrn_dt, aprv_amt, aprv_rate, aprv_term_mm, aprv_dt, aprv_valid_end_dt,
        indv_info_agr_yn, cr_inq_agr_yn, doc_submit_yn, chrg_emp_info_no, scrn_emp_info_no, save_id)
    VALUES (v_cust1, v_loan1, 'SAMPLE01', '03', DATE '2026-09-07', 12000000, 12, '원금균등', '15', 0, '생활자금', '004',
        '000-0000-0001', '샘플상사', DATE '2015-03-02', 52000000, 0, 0, 0, 850, DATE '2026-09-08',
        23.827, 23.827, 'N', '07', DATE '2026-09-10', 12000000, 6.000, 12, DATE '2026-09-10', DATE '2026-10-10',
        'Y', 'Y', 'Y', v_emp, v_emp, v_emp)
    RETURNING loan_info_app_no INTO v_app;
    UPDATE loan_info SET loan_app_no = v_app WHERE no = v_loan1;
    add_doc(v_app, '01', '신분증 사본', DATE '2026-09-07');
    add_doc(v_app, '02', '재직증명서', DATE '2026-09-08');

    -- 신청 2: 아파트 담보대출, 계약전환
    INSERT INTO loan_info_app (cust_info_no, loan_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm,
        hope_repay_mthd_cd, hope_repay_day, grace_term_mm, loan_purp_dtl, dpst_bank_cd, dpst_acct_no, cmpy_nm,
        join_cmpy_dt, annl_incm_amt, exist_loan_cnt, exist_loan_bal, annl_exist_repay_amt, cr_score, cr_inq_dt,
        coll_yn, coll_type_cd, coll_eval_amt, ltv, app_stat_cd, scrn_dt, aprv_amt, aprv_rate, aprv_term_mm, aprv_dt,
        aprv_valid_end_dt, indv_info_agr_yn, cr_inq_agr_yn, doc_submit_yn, chrg_emp_info_no, scrn_emp_info_no, save_id)
    VALUES (v_cust2, v_loan2, 'SAMPLE02', '01', DATE '2026-10-05', 60000000, 36, '만기일시', '20', 0, '주택수리', '088',
        '000-0000-0002', '샘플건설', DATE '2008-07-01', 78000000, 1, 20000000, 4800000, 910, DATE '2026-10-06',
        'Y', '01', 400000000, 12.500, '07', DATE '2026-10-14', 50000000, 4.500, 36, DATE '2026-10-15',
        DATE '2026-11-14', 'Y', 'Y', 'Y', v_emp, v_emp, v_emp)
    RETURNING loan_info_app_no INTO v_app;
    UPDATE loan_info SET loan_app_no = v_app WHERE no = v_loan2;
    add_doc(v_app, '01', '신분증 사본', DATE '2026-10-05');
    add_doc(v_app, '03', '등기부등본', DATE '2026-10-06');

    -- 신청 3: 신용대출, 계약전환 후 연체
    INSERT INTO loan_info_app (cust_info_no, loan_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm,
        hope_repay_mthd_cd, hope_repay_day, annl_incm_amt, cr_score, coll_yn, app_stat_cd, scrn_dt, aprv_amt, aprv_rate,
        aprv_term_mm, aprv_dt, aprv_valid_end_dt, indv_info_agr_yn, cr_inq_agr_yn, doc_submit_yn, chrg_emp_info_no,
        scrn_emp_info_no, save_id)
    VALUES (v_cust3, v_loan3, 'SAMPLE01', '02', DATE '2025-12-01', 10000000, 12, '만기일시', '10', 31000000, 690, 'N', '07',
        DATE '2025-12-04', 10000000, 12.000, 12, DATE '2025-12-05', DATE '2026-01-04', 'Y', 'Y', 'Y', v_emp, v_emp, v_emp)
    RETURNING loan_info_app_no INTO v_app;
    UPDATE loan_info SET loan_app_no = v_app WHERE no = v_loan3;
    add_doc(v_app, '01', '신분증 사본', DATE '2025-12-01');

    -- 신청 4: 심사중
    INSERT INTO loan_info_app (cust_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm, hope_repay_mthd_cd,
        hope_repay_day, annl_incm_amt, cr_score, coll_yn, app_stat_cd, indv_info_agr_yn, cr_inq_agr_yn, doc_submit_yn,
        chrg_emp_info_no, save_id)
    VALUES (v_cust4, 'SAMPLE01', '03', DATE '2026-12-28', 20000000, 24, '원리금균등', '25', 41000000, 790, 'N', '03',
        'Y', 'Y', 'Y', v_emp, v_emp)
    RETURNING loan_info_app_no INTO v_app;
    add_doc(v_app, '01', '신분증 사본', DATE '2026-12-28');

    -- 신청 5: 거절
    INSERT INTO loan_info_app (cust_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm, hope_repay_mthd_cd,
        hope_repay_day, annl_incm_amt, cr_score, coll_yn, app_stat_cd, scrn_dt, rjct_rsn, indv_info_agr_yn,
        cr_inq_agr_yn, doc_submit_yn, chrg_emp_info_no, scrn_emp_info_no, save_id)
    VALUES (v_cust5, 'SAMPLE01', '02', DATE '2026-12-14', 30000000, 36, '원리금균등', '05', 24000000, 540, 'N', '05',
        DATE '2026-12-17', '신용점수 기준 미달', 'Y', 'Y', 'Y', v_emp, v_emp, v_emp);

    -- 신청 6: 기존 고객의 추가 신청, 접수
    INSERT INTO loan_info_app (cust_info_no, prod_cd, app_chnl_cd, app_dt, app_amt, app_term_mm, hope_repay_mthd_cd,
        hope_repay_day, annl_incm_amt, coll_yn, app_stat_cd, indv_info_agr_yn, cr_inq_agr_yn, doc_submit_yn, save_id)
    VALUES (v_cust1, 'SAMPLE01', '04', DATE '2026-12-31', 5000000, 12, '원금균등', '15', 52000000, 'N', '01',
        'Y', 'N', 'N', v_emp);

    -- 거래원장
    add_trade(v_loan1, 1, '01', DATE '2026-09-15', NULL, 0, 0, 12000000);
    add_trade(v_loan1, 2, '02', DATE '2026-10-15', DATE '2026-09-15', 59178, 1000000, 11000000);
    add_trade(v_loan1, 3, '02', DATE '2026-11-16', DATE '2026-10-15', 57863, 1000000, 10000000);
    add_trade(v_loan1, 4, '02', DATE '2026-12-15', DATE '2026-11-16', 47671, 1000000, 9000000);
    add_trade(v_loan2, 1, '01', DATE '2026-10-20', NULL, 0, 0, 50000000);
    add_trade(v_loan2, 2, '02', DATE '2026-11-20', DATE '2026-10-20', 191095, 0, 50000000);
    add_trade(v_loan2, 3, '02', DATE '2026-12-21', DATE '2026-11-20', 191095, 0, 50000000);
    add_trade(v_loan3, 1, '01', DATE '2025-12-10', NULL, 0, 0, 10000000);
    add_trade(v_loan3, 2, '02', DATE '2026-01-12', DATE '2025-12-10', 108493, 0, 10000000);

    -- 법착: 연체 계약의 지급명령 신청
    INSERT INTO loan_info_law (loan_info_no, name, event_year, event_code, event_no, court_code, party_name,
        claim_principal_amt, claim_amt, lawsuit_req_dt, withdraw_release_yn, req_dt, save_id)
    VALUES (v_loan3, '지급명령', '2026', '차전', '0000000', '서울중앙지방법원', '박샘플', 10000000, 10000000,
        DATE '2026-12-21', 'N', DATE '2026-12-21', v_emp);

    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/
