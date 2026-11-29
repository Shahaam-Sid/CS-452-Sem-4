package com.shahaam.equipend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.shahaam.equipend.auth.User;
import com.shahaam.equipend.auth.UserRepository;
import com.shahaam.equipend.dto.SettlementRequestDTO;
import com.shahaam.equipend.dto.SettlementResponseDTO;
import com.shahaam.equipend.exceptions.InvalidAmountException;
import com.shahaam.equipend.exceptions.MemberNotInGroupException;
import com.shahaam.equipend.exceptions.RecordNotFoundException;
import com.shahaam.equipend.exceptions.UserConflictException;
import com.shahaam.equipend.models.Group;
import com.shahaam.equipend.models.Settlement;
import com.shahaam.equipend.repositories.ExpenseSplitsRepository;
import com.shahaam.equipend.repositories.GroupMembersRepository;
import com.shahaam.equipend.repositories.GroupsRepository;
import com.shahaam.equipend.repositories.SettlementsRepository;

@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock
    private SettlementsRepository settlementRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private GroupsRepository groupRepo;

    @Mock
    private GroupMembersRepository grpMemRepo;

    @Mock
    private ExpenseSplitsRepository expSpltRepo;

    @InjectMocks
    private SettlementService settlementService;

    private UUID settlementId;
    private UUID paidById;
    private UUID paidToId;
    private UUID groupId;
    private UUID loggedInUserId;
    private BigDecimal amount;
    private SettlementRequestDTO requestDTO;
    private User loggedInUser;
    private User mockPaidByUser;
    private User mockPaidToUser;
    private Group mockGroup;
    private Settlement mockSettlement;

    @BeforeEach
    void setUp() {
        settlementId = UUID.randomUUID();
        paidById = UUID.randomUUID();
        paidToId = UUID.randomUUID();
        groupId = UUID.randomUUID();
        loggedInUserId = UUID.randomUUID();
        amount = new BigDecimal("100.00");

        // record order: note, amount, paidTo, paidBy, group
        requestDTO = new SettlementRequestDTO("Dinner settlement", amount, paidToId, paidById, groupId);

        loggedInUser = new User();
        loggedInUser.setUserID(loggedInUserId);

        mockPaidByUser = new User();
        mockPaidByUser.setUserID(paidById);

        mockPaidToUser = new User();
        mockPaidToUser.setUserID(paidToId);

        mockGroup = new Group();
        mockGroup.setGroupID(groupId);

        mockSettlement = new Settlement("Dinner settlement", amount, mockPaidToUser, mockPaidByUser, mockGroup);
        mockSettlement.setSettlementID(settlementId);
        mockSettlement.setTimestamp(Instant.now());
    }

    // --- GET (SINGLE) TESTS ---

    @Test
    @DisplayName("Should return SettlementResponseDTO when valid settlement ID is provided")
    void get_Success() {
        when(settlementRepo.findById(settlementId)).thenReturn(Optional.of(mockSettlement));

        SettlementResponseDTO response = settlementService.get(settlementId);

        assertNotNull(response);
        assertEquals(settlementId, response.settlementID());
        assertEquals("Dinner settlement", response.note());
        assertEquals(amount, response.amount());
        assertEquals(paidToId, response.paidTo());
        assertEquals(paidById, response.paidBy());
        assertEquals(groupId, response.group());
        verify(settlementRepo).findById(settlementId);
    }

    @Test
    @DisplayName("Should throw RecordNotFoundException when settlement is not found by ID")
    void get_ThrowsWhenNotFound() {
        when(settlementRepo.findById(settlementId)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> settlementService.get(settlementId));

        verify(settlementRepo).findById(settlementId);
    }

    // --- ADD TESTS ---

    @Test
    @DisplayName("Should throw AccessDeniedException when loggedInUser is null or not in group")
    void add_ThrowsAccessDeniedWhenUnauthorized() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> settlementService.add(requestDTO, null));
        assertThrows(AccessDeniedException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw UserConflictException when paidBy and paidTo are the same user")
    void add_ThrowsWhenPaidByEqualsPaidTo() {
        SettlementRequestDTO selfPaymentDTO = new SettlementRequestDTO(
                "Self payment", amount, paidById, paidById, groupId
        );
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);

        assertThrows(UserConflictException.class, () -> settlementService.add(selfPaymentDTO, loggedInUser));

        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidAmountException when amount is zero or negative")
    void add_ThrowsWhenAmountNotPositive() {
        SettlementRequestDTO zeroAmountDTO = new SettlementRequestDTO(
                "Zero", BigDecimal.ZERO, paidToId, paidById, groupId
        );
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);

        assertThrows(InvalidAmountException.class, () -> settlementService.add(zeroAmountDTO, loggedInUser));

        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw RecordNotFoundException when 'paidBy' user does not exist")
    void add_ThrowsWhenPaidByUserNotFound() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(userRepo).findById(paidById);
        verify(userRepo, never()).findById(paidToId);
        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw RecordNotFoundException when 'paidTo' user does not exist")
    void add_ThrowsWhenPaidToUserNotFound() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.of(mockPaidByUser));
        when(userRepo.findById(paidToId)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(userRepo).findById(paidById);
        verify(userRepo).findById(paidToId);
        verify(groupRepo, never()).findById(any());
        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw RecordNotFoundException when group does not exist")
    void add_ThrowsWhenGroupNotFound() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.of(mockPaidByUser));
        when(userRepo.findById(paidToId)).thenReturn(Optional.of(mockPaidToUser));
        when(groupRepo.findById(groupId)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(groupRepo).findById(groupId);
        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw MemberNotInGroupException when paidBy is not in group")
    void add_ThrowsWhenMemberNotInGroup() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.of(mockPaidByUser));
        when(userRepo.findById(paidToId)).thenReturn(Optional.of(mockPaidToUser));
        when(groupRepo.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, paidById)).thenReturn(false);

        assertThrows(MemberNotInGroupException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidAmountException when amount exceeds outstanding balance")
    void add_ThrowsWhenAmountExceedsOutstanding() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.of(mockPaidByUser));
        when(userRepo.findById(paidToId)).thenReturn(Optional.of(mockPaidToUser));
        when(groupRepo.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, paidById)).thenReturn(true);
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, paidToId)).thenReturn(true);

        // outstanding = (50 - 20) - (0 - 0) = 30.00 < 100.00
        when(expSpltRepo.allRecordedSplitsBetween(groupId, paidToId, paidById)).thenReturn(new BigDecimal("50.00"));
        when(settlementRepo.allRecordedSettlementBetween(groupId, paidById, paidToId)).thenReturn(new BigDecimal("20.00"));
        when(expSpltRepo.allRecordedSplitsBetween(groupId, paidById, paidToId)).thenReturn(BigDecimal.ZERO);
        when(settlementRepo.allRecordedSettlementBetween(groupId, paidToId, paidById)).thenReturn(BigDecimal.ZERO);

        assertThrows(InvalidAmountException.class, () -> settlementService.add(requestDTO, loggedInUser));

        verify(settlementRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should save settlement when valid and within outstanding balance")
    void add_Success() {
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.findById(paidById)).thenReturn(Optional.of(mockPaidByUser));
        when(userRepo.findById(paidToId)).thenReturn(Optional.of(mockPaidToUser));
        when(groupRepo.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, paidById)).thenReturn(true);
        when(grpMemRepo.existsByGroup_GroupIDAndUser_UserID(groupId, paidToId)).thenReturn(true);

        // outstanding = (150 - 20) - (0 - 0) = 130.00 >= 100.00
        when(expSpltRepo.allRecordedSplitsBetween(groupId, paidToId, paidById)).thenReturn(new BigDecimal("150.00"));
        when(settlementRepo.allRecordedSettlementBetween(groupId, paidById, paidToId)).thenReturn(new BigDecimal("20.00"));
        when(expSpltRepo.allRecordedSplitsBetween(groupId, paidById, paidToId)).thenReturn(BigDecimal.ZERO);
        when(settlementRepo.allRecordedSettlementBetween(groupId, paidToId, paidById)).thenReturn(BigDecimal.ZERO);
        when(settlementRepo.save(any(Settlement.class))).thenAnswer(inv -> inv.getArgument(0));

        SettlementResponseDTO response = settlementService.add(requestDTO, loggedInUser);

        assertNotNull(response);
        assertEquals(amount, response.amount());
        assertEquals(paidById, response.paidBy());
        assertEquals(paidToId, response.paidTo());
        assertEquals(groupId, response.group());
        verify(settlementRepo, times(1)).save(any(Settlement.class));
    }

    // --- COUNT & LIST QUERY TESTS ---

    @Test
    @DisplayName("Should return group settlement count successfully")
    void countGroupSettlements_Success() {
        when(settlementRepo.countByGroup_GroupID(groupId)).thenReturn(5L);

        Long count = settlementService.countGroupSettlements(groupId);

        assertEquals(5L, count);
        verify(settlementRepo).countByGroup_GroupID(groupId);
    }

    @Test
    @DisplayName("Should return list of settlements for a group")
    void getGroupSettlements_Success() {
        when(settlementRepo.findByGroup_GroupID(groupId)).thenReturn(List.of(mockSettlement));

        List<SettlementResponseDTO> results = settlementService.getGroupSettlements(groupId);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(groupId, results.get(0).group());
        verify(settlementRepo).findByGroup_GroupID(groupId);
    }

    @Test
    @DisplayName("Should return list of settlements by 'paidTo' user ID")
    void getByPaidTo_Success() {
        when(settlementRepo.findByPaidTo_UserID(paidToId)).thenReturn(List.of(mockSettlement));

        List<SettlementResponseDTO> results = settlementService.getByPaidTo(paidToId);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(paidToId, results.get(0).paidTo());
        verify(settlementRepo).findByPaidTo_UserID(paidToId);
    }

    @Test
    @DisplayName("Should return list of settlements by payer 'paidBy' user ID")
    void getByPayer_Success() {
        when(settlementRepo.findByPaidBy_UserID(paidById)).thenReturn(List.of(mockSettlement));

        List<SettlementResponseDTO> results = settlementService.getByPayer(paidById);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(paidById, results.get(0).paidBy());
        verify(settlementRepo).findByPaidBy_UserID(paidById);
    }

    @Test
    @DisplayName("Should return list of settlements filtered by group and 'paidTo' user")
    void getByGroupPaidTo_Success() {
        when(settlementRepo.findByGroup_GroupIDAndPaidTo_UserID(groupId, paidToId)).thenReturn(List.of(mockSettlement));

        List<SettlementResponseDTO> results = settlementService.getByGroupPaidTo(groupId, paidToId);

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(settlementRepo).findByGroup_GroupIDAndPaidTo_UserID(groupId, paidToId);
    }

    @Test
    @DisplayName("Should return list of settlements filtered by group and 'paidBy' user")
    void getByGroupPaidBy_Success() {
        when(settlementRepo.findByGroup_GroupIDAndPaidBy_UserID(groupId, paidById)).thenReturn(List.of(mockSettlement));

        List<SettlementResponseDTO> results = settlementService.getByGroupPaidBy(groupId, paidById);

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(settlementRepo).findByGroup_GroupIDAndPaidBy_UserID(groupId, paidById);
    }
}