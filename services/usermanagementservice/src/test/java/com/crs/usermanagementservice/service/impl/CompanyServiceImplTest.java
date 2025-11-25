package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.CompanyPublicDetailsDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.*;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.EmailService;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Timeout(10)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private BusinessVerificationRepository businessVerificationRepository;

    @Mock
    private OutletRepository outletRepository;

    @Mock
    private UserOutletRepository userOutletRepository;

    @Mock
    private EmailService emailService;

    private CompanyServiceImpl companyService;

    @Mock
    private WebClient webClient;

    @Mock
    private SqsProducer sqsProducer;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;


     @Mock
     private PromotionRepository promotionRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        companyService = new CompanyServiceImpl(companyRepository, businessVerificationRepository, outletRepository, userOutletRepository, emailService, promotionRepository,sqsProducer, webClient);
    }

    @Test
    void testFindByIdReturnsCompanyWhenExists() {
        Long companyId = 1L;
        Company company = mock(Company.class);
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        Optional<Company> result = companyService.findById(companyId);
        assertTrue(result.isPresent());
        assertEquals(company, result.get());
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testFindByIdReturnsEmptyWhenNotExists() {
        Long companyId = 1L;
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());
        Optional<Company> result = companyService.findById(companyId);
        assertFalse(result.isPresent());
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testFindByAdminIdReturnsCompany() {
        Long adminId = 1L;
        Company company = mock(Company.class);
        when(companyRepository.findByAdminid(adminId)).thenReturn(company);
        Company result = companyService.findByAdminId(adminId);
        assertEquals(company, result);
        verify(companyRepository, atLeast(1)).findByAdminid(adminId);
    }

    @Test
    void testFindAllReturnsListOfCompanies() {
        List<Company> companies = Arrays.asList(mock(Company.class), mock(Company.class));
        when(companyRepository.findAll()).thenReturn(companies);
        List<Company> result = companyService.findAll();
        assertEquals(companies, result);
        verify(companyRepository, atLeast(1)).findAll();
    }

    @Test
    void testFindAllWithPageableReturnsPage() {
        CompanyServiceImpl spyService = spy(companyService);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findAll(any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findAll(pageable);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findAll(any(Pageable.class));
    }

    @Test
    void testFindByVerificationStatusWithPageableReturnsPage() {
        CompanyServiceImpl spyService = spy(companyService);
        Status status = Status.APPROVED;
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findByVerificationStatus(eq(status), any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findByVerificationStatus(status, pageable);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findByVerificationStatus(eq(status), any(Pageable.class));
    }

    @Test
    void testFindAllWithPaginationRequestReturnsPage() {
        CompanyServiceImpl spyService = spy(companyService);
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findAll(any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findAll(paginationRequest);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findAll(any(Pageable.class));
    }

    @Test
    void testFindByVerificationStatusWithPaginationRequestReturnsPage() {
        CompanyServiceImpl spyService = spy(companyService);
        Status status = Status.PENDING;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findByVerificationStatus(eq(status), any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findByVerificationStatus(status, paginationRequest);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findByVerificationStatus(eq(status), any(Pageable.class));
    }

    @Test
    void testFindAllWithPaginationRequestAndSecurityUserSuccessful() {
        CompanyServiceImpl spyService = spy(companyService);
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", Collections.singleton(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findAll(any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findAll(paginationRequest, securityUser);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findAll(any(Pageable.class));
    }

    @Test
    void testFindAllWithPaginationRequestAndSecurityUserUnauthorized() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")));
        ValidationException exception = assertThrows(ValidationException.class, () -> companyService.findAll(paginationRequest, securityUser));
        assertEquals("Access denied: Only super admins can view all companies", exception.getMessage());
    }

    @Test
    void testFindByVerificationStatusWithPaginationRequestAndSecurityUserSuccessful() {
        CompanyServiceImpl spyService = spy(companyService);
        Status status = Status.APPROVED;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", Collections.singleton(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Page<Company> page = new PageImpl<>(Collections.singletonList(mock(Company.class)));
        when(companyRepository.findByVerificationStatus(eq(status), any(Pageable.class))).thenReturn(page);
        Page<Company> result = spyService.findByVerificationStatus(status, paginationRequest, securityUser);
        assertEquals(page, result);
        verify(companyRepository, atLeast(1)).findByVerificationStatus(eq(status), any(Pageable.class));
    }

    @Test
    void testFindByVerificationStatusWithPaginationRequestAndSecurityUserUnauthorized() {
        Status status = Status.APPROVED;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")));
        ValidationException exception = assertThrows(ValidationException.class, () -> companyService.findByVerificationStatus(status, paginationRequest, securityUser));
        assertEquals("Access denied: Only super admins can view companies by status", exception.getMessage());
    }

    @Test
    void testSaveCompanyReturnsCompany() {
        Company company = mock(Company.class);
        when(companyRepository.save(company)).thenReturn(company);
        Company result = companyService.save(company);
        assertEquals(company, result);
        verify(companyRepository, atLeast(1)).save(company);
    }

    @Test
    void testDeleteCompanyWithIdSuccessful() {
        CompanyServiceImpl spyService = spy(companyService);
        Long companyId = 1L;
        Company company = mock(Company.class);
        when(company.getAdminEmail()).thenReturn("admin@test.com");
        when(company.getName()).thenReturn("Test Company");
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        boolean result = spyService.deleteCompany(companyId);
        assertTrue(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdCompanyNotFound() {
        Long companyId = 1L;
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());
        boolean result = companyService.deleteCompany(companyId);
        assertFalse(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdAdminEmailNull() {
        Long companyId = 1L;
        Company company = mock(Company.class);
        when(company.getAdminEmail()).thenReturn(null);
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        boolean result = companyService.deleteCompany(companyId);
        assertFalse(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdAndAdminEmailSuccessful() {
        CompanyServiceImpl spyService = spy(companyService);
        Long companyId = 1L;
        String adminEmail = "admin@test.com";
        Company company = mock(Company.class);
        when(company.getName()).thenReturn("Test Company");
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        boolean result = spyService.deleteCompany(companyId, adminEmail);
        assertTrue(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdAndAdminEmailCompanyNotFound() {
        Long companyId = 1L;
        String adminEmail = "admin@test.com";
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());
        boolean result = companyService.deleteCompany(companyId, adminEmail);
        assertFalse(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdException() {
        Long companyId = 1L;
        when(companyRepository.findById(companyId)).thenThrow(new RuntimeException("Database error"));
        boolean result = companyService.deleteCompany(companyId);
        assertFalse(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testDeleteCompanyWithIdAndAdminEmailException() {
        Long companyId = 1L;
        String adminEmail = "admin@test.com";
        when(companyRepository.findById(companyId)).thenThrow(new RuntimeException("Database error"));
        boolean result = companyService.deleteCompany(companyId, adminEmail);
        assertFalse(result);
        verify(companyRepository, atLeast(1)).findById(companyId);
    }

    @Test
    void testSanitizePageableForPublicWithValidSortFields() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name", "email"));
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by("name", "email"), result.getSort());
    }

    @Test
    void testSanitizePageableForPublicWithInvalidSortFields() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("invalid", "field"));
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by(Sort.Order.asc("name")), result.getSort());
    }

    @Test
    void testSanitizePageableForPublicWithMixedSortFields() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name", "invalid", "email"));
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by("name", "email"), result.getSort());
    }

    @Test
    void testSanitizePageableForPublicWithEmptySort() {
        Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by(Sort.Order.asc("name")), result.getSort());
    }

    @Test
    void testSanitizePageableWithCaseInsensitiveFields() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("NAME", "EMAIL"));
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by("NAME", "EMAIL"), result.getSort());
    }

    @Test
    void testSanitizePageableWithDescendingOrder() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("name")));
        Pageable result = companyService.sanitizePageableForPublic(pageable);
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(Sort.by(Sort.Order.desc("name")), result.getSort());
    }

    @Test
    void testGetCompaniesByCarSearchReturnsEmptyPageWithNoMatchingOutlets() {
        Set<Long> outletIds = new HashSet<>(Arrays.asList(1L, 2L));
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Company> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(companyRepository.findCompaniesByOutletIds(outletIds, pageable)).thenReturn(emptyPage);
        Page<CompanyPublicDetailsDTO> result = companyService.getCompaniesByCarSearch(outletIds, pageable);
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());
        verify(companyRepository, atLeast(1)).findCompaniesByOutletIds(outletIds, pageable);
    }

    @Test
    void testGetCompaniesByCarSearchWithEmptyOutletIds() {
        Set<Long> outletIds = new HashSet<>();
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Company> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(companyRepository.findCompaniesByOutletIds(outletIds, pageable)).thenReturn(emptyPage);
        Page<CompanyPublicDetailsDTO> result = companyService.getCompaniesByCarSearch(outletIds, pageable);
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());
        verify(companyRepository, atLeast(1)).findCompaniesByOutletIds(outletIds, pageable);
    }
}
