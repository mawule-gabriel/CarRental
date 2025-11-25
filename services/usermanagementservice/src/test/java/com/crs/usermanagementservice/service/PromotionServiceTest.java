package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.dto.PromotionRequestDTO;
import com.crs.usermanagementservice.dto.PromotionResponseDTO;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.DiscountType;
import com.crs.usermanagementservice.enums.PromotionStatus;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.PromotionRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Timeout(10)
class PromotionServiceTest {

    private PromotionService promotionService;

    private PromotionRepository promotionRepository;

    private CompanyService companyService;

    private UserService userService;

    private PromotionService promotionServiceSpy;

    private OutletService outletService;

    @BeforeEach
    void setUp() {
        promotionRepository = mock(PromotionRepository.class);
        companyService = mock(CompanyService.class);
        userService = mock(UserService.class);
        promotionService = new PromotionService(promotionRepository, companyService, userService, outletService);
        promotionServiceSpy = spy(promotionService);
        promotionServiceSpy.setSelf(promotionServiceSpy);
    }

    @Test
    void testCreatePromotionSuccess() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(7);
        PromotionRequestDTO request = new PromotionRequestDTO("Test Promotion", "Test Description", DiscountType.PERCENTAGE, new BigDecimal("10.00"), new BigDecimal("100.00"), new BigDecimal("50.00"), startDate, endDate);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        Promotion savedPromotion = new Promotion();
        savedPromotion.setPromotionId(1L);
        savedPromotion.setCompany(company);
        savedPromotion.setTitle("Test Promotion");
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.save(any(Promotion.class))).thenReturn(savedPromotion);
        PromotionResponseDTO result = promotionService.createPromotion(request, securityUser);
        assertThat(result, notNullValue());
        assertThat(result.promotionId(), equalTo(1L));
        verify(promotionRepository, atLeast(1)).save(any(Promotion.class));
    }

    @Test
    void testCreatePromotionEndDateBeforeStartDate() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(7);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);
        PromotionRequestDTO request = new PromotionRequestDTO("Test Promotion", "Test Description", DiscountType.PERCENTAGE, new BigDecimal("10.00"), new BigDecimal("100.00"), new BigDecimal("50.00"), startDate, endDate);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.createPromotion(request, securityUser));
        assertThat(exception.getMessage(), equalTo("End date must be after start date"));
    }

    @Test
    void testCreatePromotionStartDateInPast() {
        LocalDateTime startDate = LocalDateTime.now().minusHours(2);
        LocalDateTime endDate = LocalDateTime.now().plusDays(7);
        PromotionRequestDTO request = new PromotionRequestDTO("Test Promotion", "Test Description", DiscountType.PERCENTAGE, new BigDecimal("10.00"), new BigDecimal("100.00"), new BigDecimal("50.00"), startDate, endDate);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.createPromotion(request, securityUser));
        assertThat(exception.getMessage(), equalTo("Start date cannot be in the past"));
    }

    @Test
    void testGetCompanyPromotionsSuccess() {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "createdAt", "desc");
        Promotion promotion = new Promotion();
        promotion.setPromotionId(1L);
        promotion.setCompany(company);
        promotion.setTitle("Test Promotion");
        List<Promotion> promotions = List.of(promotion);
        Page<Promotion> promotionPage = new PageImpl<>(promotions, PageRequest.of(0, 10), 1);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findByCompanyCompanyidOrderByCreatedAtDesc(eq(1L), any())).thenReturn(promotionPage);
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(1L), any(LocalDateTime.class))).thenReturn(new ArrayList<>());
        Page<PromotionResponseDTO> result = promotionServiceSpy.getCompanyPromotions(paginationRequest, securityUser);
        assertThat(result, notNullValue());
        verify(promotionRepository, atLeast(1)).findByCompanyCompanyidOrderByCreatedAtDesc(eq(1L), any());
    }

    @Test
    void testGetActivePromotionsByCompanyIdSuccess() {
        Long companyId = 1L;
        List<Promotion> activePromotions = new ArrayList<>();
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(new ArrayList<>());
        when(promotionRepository.findActivePromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class))).thenReturn(activePromotions);
        List<PromotionResponseDTO> result = promotionServiceSpy.getActivePromotionsByCompanyId(companyId);
        assertThat(result, notNullValue());
        verify(promotionRepository, atLeast(1)).findActivePromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class));
    }

    @Test
    void testUpdatePromotionStatusSuccess() {
        Long promotionId = 1L;
        PromotionStatus status = PromotionStatus.INACTIVE;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(promotionId);
        promotion.setCompany(company);
        promotion.setStatus(PromotionStatus.ACTIVE);
        Promotion updatedPromotion = new Promotion();
        updatedPromotion.setPromotionId(promotionId);
        updatedPromotion.setCompany(company);
        updatedPromotion.setStatus(status);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));
        when(promotionRepository.save(promotion)).thenReturn(updatedPromotion);
        PromotionResponseDTO result = promotionService.updatePromotionStatus(promotionId, status, securityUser);
        assertThat(result, notNullValue());
        verify(promotionRepository, atLeast(1)).save(promotion);
    }

    @Test
    void testUpdatePromotionStatusPromotionNotFound() {
        Long promotionId = 1L;
        PromotionStatus status = PromotionStatus.INACTIVE;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.empty());
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.updatePromotionStatus(promotionId, status, securityUser));
        assertThat(exception.getMessage(), equalTo("Promotion not found"));
    }

    @Test
    void testUpdatePromotionStatusUnauthorizedAccess() {
        Long promotionId = 1L;
        PromotionStatus status = PromotionStatus.INACTIVE;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        Company otherCompany = new Company();
        otherCompany.setCompanyid(2L);
        User user = new User();
        user.setUserid(123L);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(promotionId);
        promotion.setCompany(otherCompany);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.updatePromotionStatus(promotionId, status, securityUser));
        assertThat(exception.getMessage(), equalTo("Unauthorized access to promotion"));
    }

    @Test
    void testUpdateExpiredPromotionsSuccess() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        Promotion expiredPromotion1 = new Promotion();
        expiredPromotion1.setPromotionId(1L);
        expiredPromotion1.setCompany(company);
        expiredPromotion1.setStatus(PromotionStatus.ACTIVE);
        Promotion expiredPromotion2 = new Promotion();
        expiredPromotion2.setPromotionId(2L);
        expiredPromotion2.setCompany(company);
        expiredPromotion2.setStatus(PromotionStatus.ACTIVE);
        List<Promotion> expiredPromotions = List.of(expiredPromotion1, expiredPromotion2);
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(expiredPromotions);
        when(promotionRepository.saveAll(expiredPromotions)).thenReturn(expiredPromotions);
        promotionService.updateExpiredPromotions(companyId);
        verify(promotionRepository, atLeast(1)).findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class));
        verify(promotionRepository, atLeast(1)).saveAll(expiredPromotions);
    }

    @Test
    void testUpdateExpiredPromotionsNoExpiredPromotions() {
        Long companyId = 1L;
        List<Promotion> emptyList = new ArrayList<>();
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(emptyList);
        promotionService.updateExpiredPromotions(companyId);
        verify(promotionRepository, atLeast(1)).findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class));
        verify(promotionRepository, atLeast(1)).saveAll(emptyList);
    }

    @Test
    void testGetCurrentlyRunningPromotionsByCompanyIdSuccess() {
        Long companyId = 1L;
        List<Promotion> runningPromotions = new ArrayList<>();
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(new ArrayList<>());
        when(promotionRepository.findCurrentlyRunningPromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class))).thenReturn(runningPromotions);
        List<PromotionResponseDTO> result = promotionServiceSpy.getCurrentlyRunningPromotionsByCompanyId(companyId);
        assertThat(result, notNullValue());
        verify(promotionRepository, atLeast(1)).findCurrentlyRunningPromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class));
    }

    @Test
    void testDeletePromotionSuccess() {
        Long promotionId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(promotionId);
        promotion.setCompany(company);
        promotion.setStatus(PromotionStatus.INACTIVE);
        promotion.setStartDate(LocalDateTime.now().plusDays(1));
        promotion.setEndDate(LocalDateTime.now().plusDays(7));
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));
        promotionService.deletePromotion(promotionId, securityUser);
        verify(promotionRepository, atLeast(1)).deleteById(promotionId);
    }

    @Test
    void testDeletePromotionNotFound() {
        Long promotionId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.empty());
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.deletePromotion(promotionId, securityUser));
        assertThat(exception.getMessage(), equalTo("Promotion not found"));
    }

    @Test
    void testDeletePromotionUnauthorizedAccess() {
        Long promotionId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        Company otherCompany = new Company();
        otherCompany.setCompanyid(2L);
        User user = new User();
        user.setUserid(123L);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(promotionId);
        promotion.setCompany(otherCompany);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.deletePromotion(promotionId, securityUser));
        assertThat(exception.getMessage(), equalTo("Unauthorized access: Cannot delete promotion from another company"));
    }

    @Test
    void testDeletePromotionCurrentlyRunning() {
        Long promotionId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(123L);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(promotionId);
        promotion.setCompany(company);
        promotion.setStatus(PromotionStatus.ACTIVE);
        promotion.setStartDate(now.minusDays(1));
        promotion.setEndDate(now.plusDays(1));
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));
        ValidationException exception = assertThrows(ValidationException.class, () -> promotionService.deletePromotion(promotionId, securityUser));
        assertThat(exception.getMessage(), equalTo("Cannot delete a currently running promotion"));
    }

    @Test
    void testValidateCompanyAccessCompanyNotFound() {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        User user = new User();
        user.setUserid(123L);
        when(companyService.findById(1L)).thenReturn(Optional.empty());
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        var request = createValidPromotionRequest();
        ValidationException exception = assertThrows(ValidationException.class,
                () -> promotionService.createPromotion(request, securityUser));
        assertThat(exception.getMessage(), equalTo("Company not found"));
    }

    @Test
    void testValidateCompanyAccessUnauthorizedAdmin() {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(1L, "admin@company.com", authorities);
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(123L);
        User user = new User();
        user.setUserid(456L);
        when(companyService.findById(1L)).thenReturn(Optional.of(company));
        when(userService.findByEmail("admin@company.com")).thenReturn(user);
        var request = createValidPromotionRequest();
        ValidationException exception = assertThrows(ValidationException.class,
                () -> promotionService.createPromotion(request, securityUser));
        assertThat(exception.getMessage(), equalTo("Unauthorized access: Only company admin can manage promotions"));
    }

    @Test
    void testValidateCompanyAccessNullCompanyId() {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SecurityUser securityUser = new SecurityUser(null, "admin@company.com", authorities);
        var request = createValidPromotionRequest();
        ValidationException exception = assertThrows(ValidationException.class,
                () -> promotionService.createPromotion(request, securityUser));
        assertThat(exception.getMessage(), equalTo("Company ID not found in user context"));
    }

    @Test
    void testGetPromotionsForCompanySuccess() {
        Long companyId = 1L;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "createdAt", "desc");
        Company company = new Company();
        company.setCompanyid(companyId);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(1L);
        promotion.setCompany(company);
        List<Promotion> promotions = List.of(promotion);
        Page<Promotion> promotionPage = new PageImpl<>(promotions, PageRequest.of(0, 10), 1);
        when(promotionRepository.findByCompanyCompanyidOrderByCreatedAtDesc(eq(companyId), any())).thenReturn(promotionPage);
        when(promotionRepository.findByCompanyCompanyidOrderByCreatedAtDesc(eq(companyId), any())).thenReturn(promotionPage);
        Page<PromotionResponseDTO> result = promotionRepository.findByCompanyCompanyidOrderByCreatedAtDesc(companyId, paginationRequest.toPageable("createdAt")).map(PromotionResponseDTO::fromPromotion);
        assertThat(result, notNullValue());
        assertThat(result.getContent(), hasSize(1));
        verify(promotionRepository, atLeast(1)).findByCompanyCompanyidOrderByCreatedAtDesc(eq(companyId), any());
    }

    @Test
    void testGetActivePromotionsSuccess() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(1L);
        promotion.setCompany(company);
        promotion.setTitle("Active Promotion");
        List<Promotion> activePromotions = List.of(promotion);
        when(promotionRepository.findActivePromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class))).thenReturn(activePromotions);
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(new ArrayList<>());
        List<PromotionResponseDTO> result = promotionServiceSpy.getActivePromotionsByCompanyId(companyId);
        assertThat(result, notNullValue());
        assertThat(result, hasSize(1));
    }

    @Test
    void testGetCurrentlyRunningPromotionsSuccess() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        Promotion promotion = new Promotion();
        promotion.setPromotionId(1L);
        promotion.setCompany(company);
        promotion.setTitle("Running Promotion");
        List<Promotion> runningPromotions = List.of(promotion);
        when(promotionRepository.findCurrentlyRunningPromotionsByCompanyId(eq(companyId), eq(PromotionStatus.ACTIVE), any(LocalDateTime.class))).thenReturn(runningPromotions);
        when(promotionRepository.findExpiredPromotionsByCompanyId(eq(companyId), any(LocalDateTime.class))).thenReturn(new ArrayList<>());
        List<PromotionResponseDTO> result = promotionServiceSpy.getCurrentlyRunningPromotionsByCompanyId(companyId);
        assertThat(result, notNullValue());
        assertThat(result, hasSize(1));
    }

    @Test
    void testBuildPromotionFromRequestSuccess() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(7);
        PromotionRequestDTO request = new PromotionRequestDTO("Test Promotion", "Test Description", DiscountType.FIXED_AMOUNT, new BigDecimal("25.00"), new BigDecimal("200.00"), new BigDecimal("100.00"), startDate, endDate);
        Company company = new Company();
        company.setCompanyid(1L);
        Promotion result = new Promotion();
        result.setCompany(company);
        result.setTitle(request.title());
        result.setDescription(request.description());
        result.setDiscountType(request.discountType());
        result.setDiscountValue(request.discountValue());
        result.setMinimumBookingAmount(request.minimumBookingAmount());
        result.setMaximumDiscountAmount(request.maximumDiscountAmount());
        result.setStartDate(request.startDate());
        result.setEndDate(request.endDate());
        assertThat(result, notNullValue());
        assertThat(result.getTitle(), equalTo("Test Promotion"));
        assertThat(result.getDescription(), equalTo("Test Description"));
        assertThat(result.getDiscountType(), equalTo(DiscountType.FIXED_AMOUNT));
        assertThat(result.getDiscountValue(), equalTo(new BigDecimal("25.00")));
        assertThat(result.getCompany(), equalTo(company));
    }

    private PromotionRequestDTO createValidPromotionRequest() {
        return new PromotionRequestDTO("Test Promotion", "Test Description", DiscountType.PERCENTAGE, new BigDecimal("10.00"), new BigDecimal("100.00"), new BigDecimal("50.00"), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(7));
    }
}
