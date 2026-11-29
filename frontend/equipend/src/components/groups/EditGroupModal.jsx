import { useState } from "react";
import { useForm, useWatch } from "react-hook-form";
import Modal from "../ui/Modal";
import Input from "../ui/Input";
import Button from "../ui/Button";
import Alert from "../ui/Alert";
import useToast from "../../hooks/useToast";
import { useUpdateGroup } from "../../hooks/useGroups";
import { createGroupUpdateRequestForm } from "../../forms/InitialForms";

// Only the fields that differ from the current group.
const changedFields = (values, group) => {
  const changes = {};
  const name = (values.name ?? "").trim();
  const description = (values.description ?? "").trim();
  if (name !== group.name) changes.name = name;
  if (description !== group.description) changes.description = description;
  return changes;
};

// Mount this only while editing, so the fields start from the latest group data.
export default function EditGroupModal({ group, onClose, title = "Edit group" }) {
  const [serverError, setServerError] = useState("");
  const updateGroup = useUpdateGroup(group.id);
  const toast = useToast();
  const {
    register,
    handleSubmit,
    control,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      ...createGroupUpdateRequestForm(),
      name: group.name,
      description: group.description,
    },
  });
  const values = useWatch({ control });
  const unchanged = Object.keys(changedFields(values, group)).length === 0;

  const submit = async (formValues) => {
    setServerError("");
    try {
      await updateGroup.mutateAsync(changedFields(formValues, group));
      toast.success("Group updated");
      onClose();
    } catch (e) {
      setServerError(e.userMessage ?? e.message);
    }
  };

  return (
    <Modal open onClose={onClose} title={title}>
      <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
        <Alert variant="error">{serverError}</Alert>
        <Input
          label="Group name"
          error={errors.name?.message}
          {...register("name", {
            validate: (v) => {
              const length = v.trim().length;
              if (!length) return "Enter a group name";
              return length <= 50 || "At most 50 characters";
            },
          })}
        />
        <Input
          label="Description"
          error={errors.description?.message}
          {...register("description", {
            maxLength: { value: 200, message: "At most 200 characters" },
          })}
        />
        <div className="flex justify-end gap-2">
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" loading={isSubmitting} disabled={unchanged}>
            Save changes
          </Button>
        </div>
      </form>
    </Modal>
  );
}
