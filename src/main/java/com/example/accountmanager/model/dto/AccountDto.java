package com.example.accountmanager.model.dto;

public record AccountDto( long id,
                          String name,
                          long balance) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private long balance;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder balance(long balance) {
            this.balance = balance;
            return this;
        }

        public AccountDto build() {
            return new AccountDto(0, name, balance);
        }
    }
}
