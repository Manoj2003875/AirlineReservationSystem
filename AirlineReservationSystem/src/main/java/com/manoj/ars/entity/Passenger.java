package com.manoj.ars.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Objects;
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Entity
//@EqualsAndHashCode
@Table(name = "passengers")
public class Passenger
{
    @Id
    @Column(name = "passenger_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer passengerId;

    @Column(unique = true)
    @NotNull(message="Passport Number is mandatory")
    private String passportNumber  ;

    @Column(name = "passenger_name", nullable = false)
    @NotBlank(message="Name is mandatory")
    private String name;

    @Email
    @NotNull(message="Email is mandatory")
    private String email;

    @OneToOne(cascade=CascadeType.ALL)
    private Address address;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private User user;

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Passenger other = (Passenger) obj;
        return Objects.equals(address, other.address) && Objects.equals(email, other.email)
                && Objects.equals(passengerId, other.passengerId)
                && Objects.equals(passportNumber, other.passportNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address, email,  name, passengerId, passportNumber);
    }


}
