import UpdateForm from "../components/profile/UpdateForm";
import useAuth from "../hooks/useAuth";
import { useUpdateCredential } from "../hooks/useProfile";
import {
  createEmailUpdateRequestForm,
  createNameUpdateRequestForm,
  createPasswordUpdateRequestForm,
  createUsernameUpdateRequestForm,
} from "../forms/authForms";

const passwordRules = (requiredMessage) => ({
  required: requiredMessage,
  minLength: { value: 8, message: "At least 8 characters" },
  maxLength: { value: 128, message: "At most 128 characters" },
});

// The "confirm with password" field shared by the first three forms.
const confirmWithPassword = {
  name: "password",
  label: "Current password",
  type: "password",
  autoComplete: "current-password",
  rules: passwordRules("Enter your current password"),
};

export default function EditProfile() {
  const { user } = useAuth();
  const name = useUpdateCredential("fullname");
  const username = useUpdateCredential("username");
  const email = useUpdateCredential("email");
  const password = useUpdateCredential("password");

  return (
    <div className="mx-auto max-w-xl space-y-6">
      <UpdateForm
        title="Full name"
        successMessage="Name updated"
        defaultValues={{ ...createNameUpdateRequestForm(), newFullName: user.fullName ?? "" }}
        fields={[
          {
            name: "newFullName",
            label: "Full name",
            autoComplete: "name",
            rules: {
              validate: (v) => {
                const value = v.trim();
                if (value.length < 3 || value.length > 100) return "Use 3-100 characters";
                return value !== user.fullName || "This is already your name";
              },
            },
          },
          confirmWithPassword,
        ]}
        onSubmit={async (values) => {
          const res = await name.mutateAsync({ ...values, newFullName: values.newFullName.trim() });
          return { newFullName: res.fullName, password: "" };
        }}
      />

      <UpdateForm
        title="Username"
        successMessage="Username updated"
        defaultValues={{ ...createUsernameUpdateRequestForm(), newUsername: user.username ?? "" }}
        fields={[
          {
            name: "newUsername",
            label: "Username",
            autoComplete: "username",
            hint: "Letters, numbers and underscores, 3-50 characters",
            rules: {
              pattern: { value: /^[a-zA-Z0-9_]{3,50}$/, message: "3-50 letters, numbers or underscores" },
              required: "Choose a username",
              validate: (v) => v !== user.username || "This is already your username",
            },
          },
          confirmWithPassword,
        ]}
        onSubmit={async (values) => {
          const res = await username.mutateAsync(values);
          return { newUsername: res.username, password: "" };
        }}
      />

      <UpdateForm
        title="Email"
        successMessage="Email updated"
        defaultValues={{ ...createEmailUpdateRequestForm(), newEmail: user.email ?? "" }}
        fields={[
          {
            name: "newEmail",
            label: "Email",
            type: "email",
            autoComplete: "email",
            rules: {
              required: "Enter your email",
              minLength: { value: 5, message: "Email is too short" },
              maxLength: { value: 128, message: "Email must be at most 128 characters" },
              pattern: { value: /^\S+@\S+\.\S+$/, message: "Enter a valid email address" },
              validate: (v) => v !== user.email || "This is already your email",
            },
          },
          confirmWithPassword,
        ]}
        onSubmit={async (values) => {
          const res = await email.mutateAsync(values);
          return { newEmail: res.email, password: "" };
        }}
      />

      <UpdateForm
        title="Password"
        submitLabel="Change password"
        successMessage="Password changed"
        defaultValues={createPasswordUpdateRequestForm()}
        fields={[
          {
            name: "currentPassword",
            label: "Current password",
            type: "password",
            autoComplete: "current-password",
            rules: passwordRules("Enter your current password"),
          },
          {
            name: "newPassword",
            label: "New password",
            type: "password",
            autoComplete: "new-password",
            rules: {
              ...passwordRules("Choose a new password"),
              validate: (v, all) =>
                v !== all.currentPassword || "Must differ from your current password",
            },
          },
          {
            name: "confirmPassword",
            label: "Confirm new password",
            type: "password",
            autoComplete: "new-password",
            rules: {
              required: "Re-enter the new password",
              validate: (v, all) => v === all.newPassword || "Passwords do not match",
            },
          },
        ]}
        onSubmit={async ({ currentPassword, newPassword }) => {
          await password.mutateAsync({ currentPassword, newPassword });
          return createPasswordUpdateRequestForm();
        }}
      />
    </div>
  );
}
