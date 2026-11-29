import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  addGroupMember,
  createGroup,
  deleteGroup,
  getGroup,
  getGroupMembers,
  getMyGroups,
  removeGroupMember,
  updateGroup,
} from "../api/groupsApi";
import useAuth from "./useAuth";
import { balanceKeys } from "./useBalances";
import { expenseKeys } from "./useExpenses";
import { settlementKeys } from "./useSettlements";

export const groupKeys = {
  all: ["groups"],
  mine: (userId) => ["groups", "mine", userId],
  detail: (id) => ["groups", "detail", id],
  members: (id) => ["groups", "detail", id, "members"],
};

export function useMyGroups() {
  const { user } = useAuth();
  return useQuery({
    queryKey: groupKeys.mine(user?.id),
    queryFn: () => getMyGroups(user.id),
    enabled: Boolean(user?.id),
  });
}

export const useGroup = (groupId) =>
  useQuery({
    queryKey: groupKeys.detail(groupId),
    queryFn: () => getGroup(groupId),
    enabled: Boolean(groupId),
  });

export const useGroupMembers = (groupId) =>
  useQuery({
    queryKey: groupKeys.members(groupId),
    queryFn: () => getGroupMembers(groupId),
    enabled: Boolean(groupId),
  });

export function useCreateGroup() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: createGroup,
    onSuccess: () => qc.invalidateQueries({ queryKey: groupKeys.all }),
  });
}

export function useAddMember(groupId) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (userId) => addGroupMember(groupId, userId),
    // "groups" is a prefix, so this refreshes the list, the detail and the members
    onSuccess: () => qc.invalidateQueries({ queryKey: groupKeys.all }),
  });
}
export function useUpdateGroup(groupId) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (changes) => updateGroup(groupId, changes),
    onSuccess: () => qc.invalidateQueries({ queryKey: groupKeys.all }),
  });
}

// The current user lost access to a group (deleted it or left it). The group page is
// still mounted, so only mark data stale; it refetches when the next page mounts.
function useForgetGroup(groupId) {
  const qc = useQueryClient();
  const { user } = useAuth();
  return () => {
    qc.setQueryData(groupKeys.mine(user?.id), (list) => list?.filter((g) => g.id !== groupId));
    for (const queryKey of [groupKeys.all, expenseKeys.all, settlementKeys.all, balanceKeys.all]) {
      qc.invalidateQueries({ queryKey, refetchType: "none" });
    }
  };
}

export function useDeleteGroup(groupId) {
  const forget = useForgetGroup(groupId);
  return useMutation({ mutationFn: () => deleteGroup(groupId), onSuccess: forget });
}

export function useLeaveGroup(groupId) {
  const { user } = useAuth();
  const forget = useForgetGroup(groupId);
  return useMutation({ mutationFn: () => removeGroupMember(groupId, user.id), onSuccess: forget });
}

// Removing someone else: the current user stays on the page.
export function useRemoveMember(groupId) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (userId) => removeGroupMember(groupId, userId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: groupKeys.all });
      qc.invalidateQueries({ queryKey: balanceKeys.all });
    },
  });
}
