import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ChevronLeft, HandCoins, LogOut, Pencil, Plus, Trash2, UserPlus } from "lucide-react";
import Card from "../components/ui/Card";
import Badge from "../components/ui/Badge";
import Button from "../components/ui/Button";
import Alert from "../components/ui/Alert";
import Spinner from "../components/ui/Spinner";
import EmptyState from "../components/ui/EmptyState";
import ConfirmDialog from "../components/ui/ConfirmDialog";
import EditGroupModal from "../components/groups/EditGroupModal";
import MemberList from "../components/groups/MemberList";
import AddMemberModal from "../components/groups/AddMemberModal";
import ExpenseList from "../components/expenses/ExpenseList";
import AddExpenseModal from "../components/expenses/AddExpenseModal";
import SettlementList from "../components/settlements/SettlementList";
import SettleUpModal from "../components/settlements/SettleUpModal";
import BalanceList from "../components/balances/BalanceList";
import useAuth from "../hooks/useAuth";
import {
  useDeleteGroup,
  useGroup,
  useGroupMembers,
  useLeaveGroup,
  useRemoveMember,
} from "../hooks/useGroups";
import useToast from "../hooks/useToast";
import { useGroupExpenses } from "../hooks/useExpenses";
import { useGroupSettlements } from "../hooks/useSettlements";
import { useGroupBalances } from "../hooks/useBalances";
import { useUserDirectory } from "../hooks/useUsers";
import { formatCurrencyCode, formatDate } from "../utils/format";

export default function GroupDetail() {
  const { groupId } = useParams();
  const [addingMember, setAddingMember] = useState(false);
  const [addingExpense, setAddingExpense] = useState(false);
  const [settling, setSettling] = useState(false);
  const [editing, setEditing] = useState(false);
  const [leaving, setLeaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [removing, setRemoving] = useState(null); // the member being removed
  const navigate = useNavigate();
  const toast = useToast();
  const deleteGroup = useDeleteGroup(groupId);
  const leaveGroup = useLeaveGroup(groupId);
  const removeMember = useRemoveMember(groupId);
  const { user } = useAuth();
  const group = useGroup(groupId);
  const members = useGroupMembers(groupId);
  const expenses = useGroupExpenses(groupId);
  const settlements = useGroupSettlements(groupId);
  const balances = useGroupBalances(group.data); // waits until the group has loaded

  // former members still appear in old expenses and payments, so look their names up too
  const directory = useUserDirectory([
    ...(members.data ?? []).map((m) => m.userId),
    ...(expenses.data ?? []).flatMap((e) => [e.paidBy, e.createdBy]),
    ...(settlements.data ?? []).flatMap((s) => [s.paidBy, s.paidTo]),
    ...(balances.data ?? []).map((b) => b.userId),
  ]);
  const memberName = (m) => directory.displayName(m.userId);

  const back = (
    <Link
      to="/dashboard/groups"
      className="mb-4 inline-flex items-center gap-1 text-sm text-gray-500 hover:text-brand-700"
    >
      <ChevronLeft size={16} /> Back to groups
    </Link>
  );

  if (group.isPending) {
    return (
      <div className="flex justify-center py-16 text-brand-600">
        <Spinner size="lg" />
      </div>
    );
  }

  if (group.isError) {
    const notFound = [403, 404].includes(group.error.response?.status);
    return (
      <div>
        {back}
        {notFound ? (
          <EmptyState
            title="Group not found"
            description="It may not exist, or you may not be a member of it."
          />
        ) : (
          <Alert variant="error" title="Could not load this group">
            <p>{group.error.userMessage}</p>
            <Button size="sm" variant="outline" className="mt-2" onClick={() => group.refetch()}>
              Try again
            </Button>
          </Alert>
        )}
      </div>
    );
  }

  const g = group.data;
  const itemProps = () => ({
    currency: g.currency,
    currentUserId: user?.id,
    getDisplayName: directory.displayName,
  });

  const isLastMember = members.data?.length === 1;

  const exitGroup = async (mutation, message) => {
    await mutation.mutateAsync();
    toast.success(message);
    navigate("/dashboard/groups", { replace: true });
  };

  return (
    <div className="space-y-6">
      <div>
        {back}
        <Card>
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <h2 className="truncate text-xl font-semibold text-gray-900">{g.name}</h2>
                <Badge variant="success">{formatCurrencyCode(g.currency)}</Badge>
              </div>
              <p className="mt-1 text-sm text-gray-500">{g.description || "No description"}</p>
              {g.createdAt && (
                <p className="mt-2 text-xs text-gray-400">Created {formatDate(g.createdAt)}</p>
              )}
            </div>
            <div className="flex flex-wrap gap-2">
              <Button variant="outline" leftIcon={<Pencil size={16} />} onClick={() => setEditing(true)}>
                Edit
              </Button>
              <Button
                variant="outline"
                leftIcon={<LogOut size={16} />}
                disabled={!members.data}
                onClick={() => setLeaving(true)}
              >
                Leave group
              </Button>
              <Button leftIcon={<UserPlus size={16} />} onClick={() => setAddingMember(true)}>
                Add member
              </Button>
            </div>
          </div>
        </Card>
      </div>

      <Card title="Your balances">
        {balances.isPending && (
          <div className="flex justify-center py-6 text-brand-600">
            <Spinner />
          </div>
        )}
        {balances.isError && (
          <Alert variant="error" title="Could not calculate balances">
            <p>{balances.error.userMessage}</p>
            <Button size="sm" variant="outline" className="mt-2" onClick={() => balances.refetch()}>
              Try again
            </Button>
          </Alert>
        )}
        {balances.data && (
          <BalanceList
            rows={balances.data}
            getDisplayName={directory.displayName}
            getAvatarName={directory.displayName}
            emptyText="No balances in this group yet. Expenses and payments that involve you will show up here."
          />
        )}
      </Card>

      <Card
        title="Expenses"
        actions={
          <Button
            size="sm"
            leftIcon={<Plus size={16} />}
            disabled={!members.data?.length}
            onClick={() => setAddingExpense(true)}
          >
            Add expense
          </Button>
        }
      >
        {expenses.isPending && (
          <div className="flex justify-center py-6 text-brand-600">
            <Spinner />
          </div>
        )}
        {expenses.isError && (
          <Alert variant="error" title="Could not load expenses">
            {expenses.error.userMessage}
          </Alert>
        )}
        {expenses.data && (
          <ExpenseList
            expenses={expenses.data}
            getItemProps={itemProps}
            emptyText="No expenses in this group yet."
          />
        )}
      </Card>

      <Card
        title="Settlements"
        actions={
          <Button
            size="sm"
            variant="outline"
            leftIcon={<HandCoins size={16} />}
            disabled={(members.data?.length ?? 0) < 2}
            onClick={() => setSettling(true)}
          >
            Settle up
          </Button>
        }
      >
        {settlements.isPending && (
          <div className="flex justify-center py-6 text-brand-600">
            <Spinner />
          </div>
        )}
        {settlements.isError && (
          <Alert variant="error" title="Could not load settlements">
            {settlements.error.userMessage}
          </Alert>
        )}
        {settlements.data && (
          <SettlementList
            settlements={settlements.data}
            getItemProps={itemProps}
            emptyText="No payments recorded in this group yet."
          />
        )}
      </Card>

      <Card title={`Members${members.data ? ` (${members.data.length})` : ""}`}>
        {members.isPending && (
          <div className="flex justify-center py-6 text-brand-600">
            <Spinner />
          </div>
        )}
        {members.isError && <Alert variant="error">{members.error.userMessage}</Alert>}
        {members.data && (
          <MemberList
            members={members.data}
            currentUserId={user?.id}
            getDisplayName={memberName}
            getUsername={(m) => directory.username(m.userId)}
            onRemove={setRemoving}
          />
        )}
      </Card>

      <Card title="Danger zone" className="border-red-200">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <p className="text-sm text-gray-500">
            Deleting a group permanently removes its expenses, payments and members. All balances
            must be settled first.
          </p>
          <Button variant="danger" leftIcon={<Trash2 size={16} />} onClick={() => setDeleting(true)}>
            Delete group
          </Button>
        </div>
      </Card>

      {editing && <EditGroupModal group={g} onClose={() => setEditing(false)} />}

      <ConfirmDialog
        open={deleting}
        onClose={() => setDeleting(false)}
        title="Delete group"
        confirmLabel="Delete group"
        onConfirm={() => exitGroup(deleteGroup, "Group deleted")}
        balanceMessage="This group still has unsettled balances. Settle them all before deleting it."
      >
        Delete <strong>{g.name}</strong> and all of its expenses and payments? This cannot be undone.
      </ConfirmDialog>

      <ConfirmDialog
        open={leaving}
        onClose={() => setLeaving(false)}
        title="Leave group"
        confirmLabel="Leave group"
        onConfirm={() => exitGroup(leaveGroup, "You left the group")}
        balanceMessage="You still have unsettled balances in this group. Settle them before leaving."
      >
        {isLastMember ? (
          <>
            You are the last member, so leaving will <strong>permanently delete</strong> this group and
            its history.
          </>
        ) : (
          <>
            Leave <strong>{g.name}</strong>? You will lose access to it.
          </>
        )}
      </ConfirmDialog>

      <ConfirmDialog
        open={Boolean(removing)}
        onClose={() => setRemoving(null)}
        title="Remove member"
        confirmLabel="Remove"
        onConfirm={async () => {
          await removeMember.mutateAsync(removing.userId);
          toast.success("Member removed");
          setRemoving(null);
        }}
        balanceMessage="This member still has unsettled balances in this group, so they cannot be removed yet."
      >
        {removing && (
          <>
            Remove <strong>{memberName(removing)}</strong> from this group? Their past expenses will
            stay in the history.
          </>
        )}
      </ConfirmDialog>

      <AddMemberModal
        open={addingMember}
        onClose={() => setAddingMember(false)}
        groupId={groupId}
        existingMemberIds={(members.data ?? []).map((m) => m.userId)}
      />

      {members.data && (
        <>
          <AddExpenseModal
            open={addingExpense}
            onClose={() => setAddingExpense(false)}
            group={g}
            members={members.data}
            getDisplayName={memberName}
          />
          <SettleUpModal
            open={settling}
            onClose={() => setSettling(false)}
            group={g}
            members={members.data}
            getDisplayName={memberName}
          />
        </>
      )}
    </div>
  );
}