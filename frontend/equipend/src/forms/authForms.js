export const AuthenticateRequestForm = Object.freeze({
  identifier: "",
  password: ""
});

export const RegisterRequestForm = Object.freeze({
  fullName: "",
  username: "",
  email: "",
  dob: "",
  country: "",
  password: ""
});

export const createAuthenticateRequestForm = () => ({ ...AuthenticateRequestForm });
export const createRegisterRequestForm = () => ({ ...RegisterRequestForm });
export const UsernameUpdateRequestForm = Object.freeze({ newUsername: "", password: "" });
export const NameUpdateRequestForm = Object.freeze({ newFullName: "", password: "" });
export const EmailUpdateRequestForm = Object.freeze({ newEmail: "", password: "" });
// confirmPassword is UI-only and is never sent
export const PasswordUpdateRequestForm = Object.freeze({
currentPassword: "",
newPassword: "",
confirmPassword: "",
});

export const createUsernameUpdateRequestForm = () => ({ ...UsernameUpdateRequestForm });
export const createNameUpdateRequestForm = () => ({ ...NameUpdateRequestForm });
export const createEmailUpdateRequestForm = () => ({ ...EmailUpdateRequestForm });
export const createPasswordUpdateRequestForm = () => ({ ...PasswordUpdateRequestForm });
