package com.shahaam.equipend.exceptions;

public class RemainingBalanceException extends RuntimeException {
    public RemainingBalanceException(String groupID) {
        super(groupID + " has remaining balance, cannot delete group");
    }
    public RemainingBalanceException(String groupID, String userID) {
        super(userID + " balance is not 0, cannot be removed from group " + groupID);
    }
}
