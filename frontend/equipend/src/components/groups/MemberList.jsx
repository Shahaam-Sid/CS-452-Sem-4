import Avatar from "../ui/Avatar";
import Badge from "../ui/Badge";
import Button from "../ui/Button";
import { formatDate, shortId } from "../../utils/format";
import { cn } from "../../utils/cn";

// getDisplayName / getAvatarName / getUsername receive the member ({ userId, joinedAt }).
export default function MemberList({
  members = [],
  currentUserId,
  getDisplayName = (m) => `Member ${shortId(m.userId)}`,
  getAvatarName = (m) => getDisplayName(m),
  getUsername = () => null,
  onRemove, // (member) => void; the button is hidden on your own row (use "Leave group")
  removeLabel = "Remove",
  emptyText = "No members yet.",
  className,
}) {
  if (members.length === 0) return <p className="text-sm text-gray-500">{emptyText}</p>;

  return (
    <ul className={cn("divide-y divide-gray-100", className)}>
      {members.map((m) => {
        const username = getUsername(m);
        const details = [username && `@${username}`, m.joinedAt && `Joined ${formatDate(m.joinedAt)}`]
          .filter(Boolean)
          .join(" · ");

        return (
          <li key={m.userId} className="flex items-center gap-3 py-3">
            <Avatar name={getAvatarName(m)} />
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-medium text-gray-900">{getDisplayName(m)}</p>
              {details && <p className="truncate text-xs text-gray-500">{details}</p>}
            </div>
            {currentUserId && m.userId === currentUserId && <Badge variant="info">You</Badge>}
            {onRemove && m.userId !== currentUserId && (
              <Button
                size="sm"
                variant="ghost"
                className="text-red-600 hover:bg-red-50"
                aria-label={`${removeLabel} ${getDisplayName(m)}`}
                onClick={() => onRemove(m)}
              >
                {removeLabel}
              </Button>
            )}
          </li>
        );
      })}
    </ul>
  );
}