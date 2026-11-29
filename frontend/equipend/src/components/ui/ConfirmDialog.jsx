import { useState } from "react";
import Modal from "./Modal";
import Button from "./Button";
import Alert from "./Alert";

const UUID = /[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/i;

// onConfirm may be async; if it throws, the dialog stays open and shows the error.
// balanceMessage replaces server messages that contain raw ids.
export default function ConfirmDialog({
  open,
  onClose,
  onConfirm,
  title,
  children,
  confirmLabel = "Confirm",
  cancelLabel = "Cancel",
  variant = "danger",
  balanceMessage,
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  const close = () => {
    if (busy) return; // don't allow closing while the request is running
    setError("");
    onClose();
  };

  const confirm = async () => {
    setError("");
    setBusy(true);
    try {
      await onConfirm();
    } catch (e) {
      const message = e.userMessage ?? e.message;
      setError(balanceMessage && UUID.test(message) ? balanceMessage : message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={close}
      title={title}
      size="sm"
      footer={
        <>
          <Button variant="outline" onClick={close} disabled={busy}>
            {cancelLabel}
          </Button>
          <Button variant={variant} onClick={confirm} loading={busy}>
            {confirmLabel}
          </Button>
        </>
      }
    >
      <div className="space-y-3">
        <Alert variant="error">{error}</Alert>
        <div className="text-sm text-gray-600">{children}</div>
      </div>
    </Modal>
  );
}
