package com.shahaam.equipend.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.shahaam.equipend.auth.User;
import com.shahaam.equipend.auth.UserRepository;
import com.shahaam.equipend.dto.GroupMemberRequestDTO;
import com.shahaam.equipend.dto.GroupMemberResponseDTO;
import com.shahaam.equipend.exceptions.MemberNotInGroupException;
import com.shahaam.equipend.exceptions.RecordNotFoundException;
import com.shahaam.equipend.exceptions.RemainingBalanceException;
import com.shahaam.equipend.exceptions.UniqueIdentifierAlreaydExistsException;
import com.shahaam.equipend.models.Group;
import com.shahaam.equipend.models.GroupMember;
import com.shahaam.equipend.models.GroupMemberID;
import com.shahaam.equipend.repositories.GroupMembersRepository;
import com.shahaam.equipend.repositories.GroupsRepository;
import com.shahaam.equipend.repositories.SettlementsRepository;

@ExtendWith(MockitoExtension.class)
class GroupMemberServiceTest {

    @Mock
    private GroupMembersRepository grpMemberRepo;
    @Mock
    private GroupsRepository groupsRepo;
    @Mock
    private UserRepository userRepo;
    @Mock
    private SettlementsRepository settlementsRepo;

    @InjectMocks
    private GroupMemberService groupMemberService;

    private UUID userId;
    private UUID loggedInUserId;
    private UUID groupId;
    private User user;
    private User loggedInUser;
    private Group group;
    private GroupMember groupMember;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        loggedInUserId = UUID.randomUUID();
        groupId = UUID.randomUUID();

        user = new User();
        user.setUserID(userId);

        loggedInUser = new User();
        loggedInUser.setUserID(loggedInUserId);

        group = new Group();
        group.setGroupID(groupId);

        groupMember = new GroupMember(group, user);
        groupMember.setJoinedAt(Instant.now());
    }

    @Test
    void testAddGroupMember_Success() {
        GroupMemberRequestDTO request = new GroupMemberRequestDTO(
                userId,
                groupId,
                Instant.now()
        );

        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(false);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(true);

        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(groupsRepo.findById(groupId)).thenReturn(Optional.of(group));
        when(grpMemberRepo.save(any(GroupMember.class))).thenReturn(groupMember);

        GroupMemberResponseDTO response = groupMemberService.add(request, loggedInUser);

        assertNotNull(response);
        assertEquals(userId, response.user());
        assertEquals(groupId, response.group());

        verify(grpMemberRepo, times(1)).existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId);
        verify(grpMemberRepo, times(1)).existsByGroup_GroupIDAndUser_UserID(groupId, userId);
        verify(userRepo, times(1)).existsById(userId);
        verify(groupsRepo, times(1)).existsById(groupId);
        verify(grpMemberRepo, times(1)).save(any(GroupMember.class));
    }

    @Test
    void testAddGroupMember_AlreadyExists_ThrowsException() {
        GroupMemberRequestDTO request = new GroupMemberRequestDTO(
                userId,
                groupId,
                Instant.now()
        );

        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(true);

        assertThrows(
                UniqueIdentifierAlreaydExistsException.class,
                () -> groupMemberService.add(request, loggedInUser)
        );

        verify(grpMemberRepo, times(1)).existsByGroup_GroupIDAndUser_UserID(groupId, userId);
        verify(userRepo, never()).existsById(any());
        verify(grpMemberRepo, never()).save(any());
    }

    @Test
    void testAddGroupMember_UserNotFound_ThrowsException() {
        GroupMemberRequestDTO request = new GroupMemberRequestDTO(
                userId,
                groupId,
                Instant.now()
        );

        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(false);
        when(userRepo.existsById(userId)).thenReturn(false);

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> groupMemberService.add(request, loggedInUser)
        );

        assertTrue(exception.getMessage().contains("User"));
        verify(groupsRepo, never()).existsById(any());
        verify(grpMemberRepo, never()).save(any());
    }

    @Test
    void testAddGroupMember_GroupNotFound_ThrowsException() {
        GroupMemberRequestDTO request = new GroupMemberRequestDTO(
                userId,
                groupId,
                Instant.now()
        );

        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(false);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(false);

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> groupMemberService.add(request, loggedInUser)
        );

        assertTrue(exception.getMessage().contains("Group"));
        verify(grpMemberRepo, never()).save(any());
    }

    @Test
    void testGetGroupMember_Success() {
        when(grpMemberRepo.findById(any(GroupMemberID.class))).thenReturn(Optional.of(groupMember));

        GroupMemberResponseDTO response = groupMemberService.get(groupId, userId);

        assertNotNull(response);
        assertEquals(userId, response.user());
        assertEquals(groupId, response.group());
        verify(grpMemberRepo, times(1)).findById(any(GroupMemberID.class));
    }

    @Test
    void testGetGroupMember_NotFound_ThrowsException() {
        when(grpMemberRepo.findById(any(GroupMemberID.class))).thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> groupMemberService.get(groupId, userId)
        );
    }

    @Test
    void testGetByGroup() {
        when(grpMemberRepo.findByGroup_GroupID(groupId)).thenReturn(List.of(groupMember));

        List<GroupMemberResponseDTO> members = groupMemberService.getByGroup(groupId);

        assertEquals(1, members.size());
        assertEquals(groupId, members.get(0).group());
        verify(grpMemberRepo, times(1)).findByGroup_GroupID(groupId);
    }

    @Test
    void testGetByUser() {
        when(grpMemberRepo.findByUser_UserID(userId)).thenReturn(List.of(groupMember));

        List<GroupMemberResponseDTO> members = groupMemberService.getByUser(userId);

        assertEquals(1, members.size());
        assertEquals(userId, members.get(0).user());
        verify(grpMemberRepo, times(1)).findByUser_UserID(userId);
    }

    @Test
    void testRemoveUser_Success() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, user.getUserID())).thenReturn(true);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(true);
        when(settlementsRepo.netBalance(groupId, userId)).thenReturn(BigDecimal.ZERO);

        groupMemberService.removeMember(groupId, userId, user);

        verify(grpMemberRepo, times(1)).deleteById(new GroupMemberID(groupId, userId));
    }

    @Test
    void testRemoveUser_ThrowRecordNotFoundOfUser() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, user.getUserID())).thenReturn(true);
        when(userRepo.existsById(userId)).thenReturn(false);

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> groupMemberService.removeMember(groupId, userId, user)
        );

        assertTrue(exception.getMessage().contains("User"));
        verify(grpMemberRepo, never()).deleteById(any());
    }

    @Test
    void testRemoveUser_ThrowRecordNotFoundOfGroup() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, user.getUserID())).thenReturn(true);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(false);

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> groupMemberService.removeMember(groupId, userId, user)
        );

        assertTrue(exception.getMessage().contains("Group"));
        verify(grpMemberRepo, never()).deleteById(any());
    }

    @Test
    void testRemoveUser_ThrowMemberNotInGroup() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, loggedInUserId)).thenReturn(true);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(false);

        MemberNotInGroupException exception = assertThrows(
                MemberNotInGroupException.class,
                () -> groupMemberService.removeMember(groupId, userId, loggedInUser)
        );

        assertTrue(exception.getMessage().contains("not in Group"));
        verify(grpMemberRepo, never()).deleteById(any());
    }

    @Test
    void testRemoveUser_ThrowsRemainingBalanceException() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, user.getUserID())).thenReturn(true);
        when(userRepo.existsById(userId)).thenReturn(true);
        when(groupsRepo.existsById(groupId)).thenReturn(true);
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, userId)).thenReturn(true);
        when(settlementsRepo.netBalance(groupId, userId)).thenReturn(BigDecimal.ONE);

        RemainingBalanceException exception = assertThrows(
                RemainingBalanceException.class,
                () -> groupMemberService.removeMember(groupId, userId, user)
        );

        assertTrue(exception.getMessage().contains("balance is not 0"));
        verify(grpMemberRepo, never()).deleteById(any());
    }
    @Test
    void testRemoveUser_LoggedInUserNotInGroup_ThrowsAccessDeniedException() {
        when(grpMemberRepo.existsByGroup_GroupIDAndUser_UserID(groupId, user.getUserID())).thenReturn(false);

        assertThrows(
                AccessDeniedException.class,
                () -> groupMemberService.removeMember(groupId, userId, user)
        );

        verify(userRepo, never()).existsById(any());
        verify(grpMemberRepo, never()).deleteById(any());
    }
    
}