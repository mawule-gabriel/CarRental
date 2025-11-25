package com.crs.authservice.service.Interface;
import com.crs.authservice.exceptions.PasswordsMismatchException;
import com.crs.authservice.exceptions.UserAlreadyExistsException;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.utils.ConfirmPasswordValidator;
import org.springframework.web.multipart.MultipartFile;

public interface Registration<T> {



     void registerAccount(T t, MultipartFile ...files);

       default  void validate(UserRepository userRepository, AccountCreationRequest creationRequest) {

           var userExists = userRepository.findUserByEmail(creationRequest.email());
           if (userExists != null) {
               throw new UserAlreadyExistsException("user already exist,login in to continue");
           }
           if (!ConfirmPasswordValidator.match(creationRequest.password(), creationRequest.confirmPassword())) {
               throw new PasswordsMismatchException("password and confirmPassword do not match");

           }



       }

}
