package com.quocduy.library.exception;

public class LoanLimitExceededException extends RuntimeException {
    public LoanLimitExceededException(int memberId, int maxLoans) {
        super("Thành viên " + memberId + " đã mượn tối đa " + maxLoans + " cuốn sách");
    }
}
