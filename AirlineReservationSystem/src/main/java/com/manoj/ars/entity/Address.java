package com.manoj.ars.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
public class Address {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int addrid;

    @NotNull(message="House Number is mandatory")
    @Min(value=1, message="House Number cannot be less than one")
    private int houseNumber;

    private String area;

    @NotBlank(message = "City is Mandatory")
    private String city;

    @NotBlank(message = "State is Mandatory")
    private String state;

    @NotNull(message="Pincode is mandatory")
    @Min(value=100000, message="Pin code should be 6 digits and first digit should be more than one")
    @Max(value=999999, message="Pin code should be 6 digits ")
    private String pincode;

}


