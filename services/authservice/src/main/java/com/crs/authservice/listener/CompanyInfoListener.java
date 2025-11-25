package com.crs.authservice.listener;

import com.crs.authservice.entity.User;
import com.crs.authservice.exceptions.CompanyAssociationException;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.response.CompanyInfoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.crs.authservice.constants.StringConstants.COMPANY_INFO_QUEUE;

@Service
@RequiredArgsConstructor
public class CompanyInfoListener {
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;


    @SqsListener(value = COMPANY_INFO_QUEUE)
    public void addCompanyToUser(String messagePayload) {

        try {
            CompanyInfoResponse response = objectMapper.readValue(messagePayload, CompanyInfoResponse.class);

            Optional<User> user = userRepository.findById(response.adminId());

            if (user.isEmpty()) {
                throw new UsernameNotFoundException(" user does not exist");
            }

            User companyOwner = user.get();

            companyOwner.setCompanyId(response.companyId());
            userRepository.save(companyOwner);

        } catch (Exception e) {
            throw new CompanyAssociationException(" failed to associated user with company" + e.getMessage());
        }


    }


}
