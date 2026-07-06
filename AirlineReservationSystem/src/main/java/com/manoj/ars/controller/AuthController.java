package com.manoj.ars.controller;


import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException.BadRequest;

import com.manoj.ars.entity.Flight;
import com.manoj.ars.entity.Passenger;
import com.manoj.ars.entity.User;
import com.manoj.ars.exception.InvalidRequestExceptionResponse;
import com.manoj.ars.dto.LoginRequest;
import com.manoj.ars.dto.MessageResponse;
import com.manoj.ars.repository.RoleRepository;
import com.manoj.ars.repository.UserRepository;
import com.manoj.ars.secure.services.UserDetailsServiceImpl;
import com.manoj.ars.util.JwtUtil;



@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    BCryptPasswordEncoder encoder;

    @Autowired
    JwtUtil jutil;

    @Autowired
    UserDetailsServiceImpl uservice;

    @Autowired
    AuthenticationManager authmanager;

    /*This method is used for user login using username and
     *password and to generate jwt token by using generate token method
     */
    @GetMapping("/home")
    public EntityModel<Object> homeuser(){
        EntityModel<Object> entityModel= EntityModel.of(new MessageResponse("******Welcome To AirLine Reservation System******"));
        Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).registerUser(null)).withRel("NEW USER");
        entityModel.add(link1);
        Link link2 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).signin(null)).withRel("EXISTING USER");
        entityModel.add(link2);
        return entityModel;
    }

    @PostMapping("/login")
    public EntityModel<Object> signin(@RequestBody LoginRequest request){

        try {
            authmanager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword()));


            UserDetails udservice=uservice.loadUserByUsername(request.getUsername());
            String token = jutil.generateToken(udservice);
            Optional<User> optional = userRepository.findByUsername(request.getUsername());
            if (!optional.isPresent()) {
                throw new NoSuchElementException("user not exist");
            }
            User user  = optional.get();

            if(user.getUrole().getName().equals("ROLE_USER")) {
                EntityModel<Object> entityModel= EntityModel.of(new MessageResponse(token));
                Passenger passenger = null;
                Link link1 = WebMvcLinkBuilder.linkTo(methodOn(UserController.class).addNewPassenger(user.getUserId(), passenger)).withRel("To add Passenger Details");
                entityModel.add(link1);

                Link link4 = WebMvcLinkBuilder.linkTo(methodOn(UserController.class).getPassengerByPassportNumber(null )).withRel("To Get Passenger Details By Passport Number");
                entityModel.add(link4);

                return entityModel;

            }
            else {
                EntityModel<Object> entityModel= EntityModel.of(new MessageResponse(token));
                Flight flight = null;
                Link link1 = WebMvcLinkBuilder.linkTo(methodOn(AdminController.class).addNewFlight(flight)).withRel("Add Flight");
                Link link2 = WebMvcLinkBuilder.linkTo(methodOn(AdminController.class).getAllResaervationsByFlight(0)).withRel("To see all the Reservations in a Flight");
                Link link3 = WebMvcLinkBuilder.linkTo(methodOn(AdminController.class).cancelFlightById(0)).withRel("To Cancel a Flight");
                Link link4 = WebMvcLinkBuilder.linkTo(methodOn(AdminController.class).getAllFlights()).withRel("To see all Flight Details");


                entityModel.add(link1);
                entityModel.add(link2);
                entityModel.add(link3);
                entityModel.add(link4);
                return entityModel;}
        }
        catch(NoSuchElementException | BadRequest ex) {

            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
            return EntityModel.of(response);
        }
    }

    @PostMapping("/register")
    public EntityModel<Object> registerUser(@Valid @RequestBody User user) {
        try {
            Optional<User> optional = userRepository.findByUsername(user.getUsername());
            if (optional.isPresent()) {
                throw new NoSuchElementException("user already exist with the username: "+user.getUsername());
            }
            Optional<User> otional = userRepository.findByEmail(user.getEmail());
            if (otional.isPresent()) {
                throw new NoSuchElementException("user already exist with the email : "+user.getEmail());
            }
            user.setPassword(this.encoder.encode(user.getPassword()));
            userRepository.save(user);
            EntityModel<Object> entityModel= EntityModel.of(new MessageResponse("User registered Successfully............"));
            Link link1 = WebMvcLinkBuilder.linkTo(methodOn(this.getClass()).signin(null)).withRel("LOGIN");
            entityModel.add(link1);



            return entityModel;}
        catch(NoSuchElementException | BadRequest ex) {

            InvalidRequestExceptionResponse response = new InvalidRequestExceptionResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage());
            return EntityModel.of(response);
        }
    }



    @GetMapping("/user")
    public ResponseEntity<List<User>> findAllusers() {


        List<User> users=userRepository.findAll();

        return ResponseEntity.ok(users);
    }
}
