package com.crs.authservice.listener;

import com.crs.authservice.entity.User;
import com.crs.authservice.exceptions.OutletAssociationException;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.response.EmployeeInfoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.crs.authservice.constants.StringConstants.EMPLOYEE_INFO_QUEUE;


@Service
@RequiredArgsConstructor
public class EmployeeInfoListener {
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    @SqsListener(value = EMPLOYEE_INFO_QUEUE)
    public void associateUserToOutlet(String messagePayload) {

        Logger logger = LoggerFactory.getLogger(EmployeeInfoResponse.class);

        try {


            EmployeeInfoResponse response = objectMapper.readValue(messagePayload, EmployeeInfoResponse.class);

            logger.info("received a payload with  details:{}", response.outletId());
            logger.info("received a payload with  details:{}", response.userId());
            Optional<User> employee = userRepository.findById(response.userId());
            if (employee.isEmpty()) {

                throw new UsernameNotFoundException("user not found");

            }

            User user = employee.get();
            user.setOutletId(response.outletId());
            userRepository.save(user);


        } catch (Exception e) {
            throw new OutletAssociationException(" failed to associate user" + e.getCause());
        }


    }
}
