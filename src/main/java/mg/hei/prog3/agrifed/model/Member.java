package mg.hei.prog3.agrifed.model;

import java.time.LocalDate;

/**
 * Un membre appartient a la FEDERATION. Son appartenance a une ou plusieurs
 * collectivites est portee par l'entite Membership.
 */
public class Member {

    private String id;

    private String lastName;

    private String firstName;

    private LocalDate birthDate;

    private Gender gender;

    private String address;

    private String job;

    private String phone;

    private String email;

    /** Date de premiere adhesion a la federation (la plus ancienne de ses Membership). */
    private LocalDate federationJoinDate;

    public Member() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getJob() { return job; }
    public void setJob(String job) { this.job = job; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getFederationJoinDate() { return federationJoinDate; }
    public void setFederationJoinDate(LocalDate federationJoinDate) { this.federationJoinDate = federationJoinDate; }
}
