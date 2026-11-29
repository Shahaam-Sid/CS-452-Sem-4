import { useState } from "react";
import { useForm } from "react-hook-form";
import Card from "../ui/Card";
import Input from "../ui/Input";
import Button from "../ui/Button";
import Alert from "../ui/Alert";
import useToast from "../../hooks/useToast";

// One independent card + form.
// fields: [{ name, label, type?, autoComplete?, hint?, rules }]
// onSubmit(values) returns the values the form should be reset to.
export default function UpdateForm({
  title,
  subtitle,
  fields,
  defaultValues,
  onSubmit,
  submitLabel = "Save",
  successMessage = "Saved",
}) {
  const [serverError, setServerError] = useState("");
  const toast = useToast();
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm({ defaultValues });

  const submit = async (values) => {
    setServerError("");
    try {
      reset(await onSubmit(values));
      toast.success(successMessage);
    } catch (e) {
      setServerError(e.userMessage ?? e.message);
    }
  };

  return (
    <Card title={title} subtitle={subtitle}>
      <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
        <Alert variant="error">{serverError}</Alert>
        {fields.map(({ name, rules, ...inputProps }) => (
          <Input
            key={name}
            {...inputProps}
            error={errors[name]?.message}
            {...register(name, rules)}
          />
        ))}
        <div className="flex justify-end">
          <Button type="submit" loading={isSubmitting}>
            {submitLabel}
          </Button>
        </div>
      </form>
    </Card>
  );
}
