package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;
import java.util.Objects;
import java.time.ZoneId;

/**
 * Domain model representing a user of the PartyFlow application.
 *
 * <p>Stores the user's personal information, login credentials,
 * account type, and gender. Provides a constructor and getter/setter
 * methods to initialize and manage these attributes.</p>
 */


public class User {
    private String name;
    private String surname;
    private String email;
    private String pwd;
    private LocalDate dateOfBirth;
    private AccountType accountType;
    private Gender gender;


    public User(String name, String surname, String email, String pwd,
                    LocalDate dateOfBirth, AccountType accountType, Gender gender) throws DomainConstraintViolationException {


        this.setName(name);
        this.setSurname(surname);
        this.setEmail(email);
        this.setPwd(pwd);
        this.setDateOfBirth(dateOfBirth);
        this.setAccountType(accountType);
        this.setGender(gender);

    }



    // GETTER
    public String getName(){
        return this.name;
    }

    public String getSurname(){
        return this.surname;
    }

    public String getEmail(){
        return this.email;
    }

    public String getPwd(){
        return this.pwd;
    }

    public LocalDate getDateOfBirth(){
        return this.dateOfBirth;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public Gender getGender() {
        return gender;
    }


    // SETTER
    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public void setPwd (String pwd)  {
        this.pwd = pwd;
    }

    //un LocalDate rappresenta già una data che esiste nel calendario,
    // ma potrebbe non essere valida come data di nascita
    public void setDateOfBirth (LocalDate date) throws DomainConstraintViolationException {
        if (date != null && date.isAfter(LocalDate.now(ZoneId.systemDefault()))) {
            throw new DomainConstraintViolationException(
                    "Date of birth cannot be in the future.");
        }

        this.dateOfBirth = date;
    }

    public void setAccountType (AccountType accountType){
        this.accountType = accountType;
    }

    public void setGender (Gender gender){
        this.gender = gender;
    }



    // ------------------------ Set properties ------------------------------
    /**
     * Determines whether the specified object is equal to this user.
     *
     * <p>Two User instances are considered equal if they have
     * the same email address, regardless of their other attributes.</p>
     *
     * @param obj the object to compare with this user
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public final boolean equals(Object obj) {

        // Checks whether both references point to the same object in memory.
        // If so, no further comparison is required.
        if (this == obj) {
            return true;
        }

        // Checks whether the specified object is an instance of User
        // or one of its subclasses.
        // Returns false if the object is null or has an incompatible type.
        // Otherwise, pattern matching creates a User reference named 'other',
        // avoiding an explicit cast.
        if (!(obj instanceof User other)) {
            return false;
        }

        // Compares the email addresses of the two users, defining equality
        // independently of their other attributes.
        // Objects.equals() also safely handles null values.
        return Objects.equals(this.getEmail(), other.getEmail());
    }

    /**
     * Computes the hash code of this user based exclusively on its email address.
     *
     * <p>Ensures consistency with the equals() method by guaranteeing
     * that users considered equal produce the same hash code.</p>
     *
     * @return the hash code of this user
     */
    @Override
    public final int hashCode() {

        // Computes the hash code using the same attribute involved in equals().
        // This ensures that equal users are assigned to the same bucket
        // when stored in a hash-based collection, such as HashSet.
        return Objects.hash(this.getEmail());
    }
    // ----------------------------------------------------------------------
}
