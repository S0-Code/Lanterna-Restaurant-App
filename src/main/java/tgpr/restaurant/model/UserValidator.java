package tgpr.restaurant.model;

import tgpr.framework.Error;
import tgpr.framework.ErrorList;


import java.util.List;
import java.util.regex.Pattern;

public class UserValidator {


    public static Error isValidEmail(String email) {
        if (email == null || email.isBlank())
            return new Error("email required", User.Fields.Email);

        // Expression régulière pour une adresse e-mail standard
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

        if (!Pattern.matches(emailRegex, email))
            return new Error("invalid email", User.Fields.Email);

        return Error.NOERROR;
    }


    public static Error isValidAvailableEmail(String email) {
        var error = isValidEmail(email);
        if (error != Error.NOERROR)
            return error;
        if (User.getByEmail(email) != null)
            return Error.NOERROR;
        else
            return new Error("Please create an account", User.Fields.Email);

    }


//    public static Error isValidPassword(String password) {
//        if (password == null || password.isBlank())
//            return new Error("password required", User.Fields.Password);
//        if (!Pattern.matches("[a-zA-Z0-9]{3,}", password))
//            return new Error("invalid password", User.Fields.Password);
//        return Error.NOERROR;
//    }



//    public static List<Error> validate(User user) {
//        var errors = new ErrorList();
//
//        // field validations
//        errors.add(isValidEmail(user.getEmail()));
//
//        // cross-fields validations
//        if (user.getProfile() != null && !user.getProfile().isBlank() && user.getProfile().equals(user.getEmail()))
//            errors.add("profile must be different from pseudo", User.Fields.Profile);
//
//        return errors;
//    }


}
