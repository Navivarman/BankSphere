package entity;

import exception.DuplicateCustomerException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String nationalId;
    private List<Account> accounts;

    public Customer() {
        this.accounts = new ArrayList<>();
    }

    public Customer(int customerId, String firstName, String lastName, String email, String nationalId) {
        this();
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.nationalId = nationalId;
    }

    public void openAccount(Account account) {
        if (account != null) {
            account.setCustomerId(this.customerId);
            this.accounts.add(account);
        }
    }

    public static void validateUniqueNationalId(String nationalId, Set<String> registeredNationalIds)
            throws DuplicateCustomerException {
        if (nationalId != null && registeredNationalIds != null && registeredNationalIds.contains(nationalId)) {
            throw new DuplicateCustomerException("NationalID already exists: " + nationalId);
        }
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts != null ? accounts : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Customer{customerId=" + customerId + ", name='" + firstName + " " + lastName
                + "', email='" + email + "', nationalId='" + nationalId + "'}";
    }
}