import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateCredential } from "../api/usersApi";
import useAuth from "./useAuth";
import { userKeys } from "./useUsers";

// field: "username" | "fullname" | "email" | "password"
export function useUpdateCredential(field) {
  const qc = useQueryClient();
  const { user, updateUser } = useAuth();
  return useMutation({
    mutationFn: (payload) => updateCredential(field, user.id, payload),
    onSuccess: (response) => {
      updateUser(response);
      qc.invalidateQueries({ queryKey: userKeys.detail(user.id) }); // cached display name
      qc.invalidateQueries({ queryKey: ["users", "search"] });
    },
  });
}
