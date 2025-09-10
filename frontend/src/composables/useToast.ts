import { useNotification } from './useNotification'

export function useToast() {
  const { success, error, warning, info } = useNotification()
  
  return {
    showSuccess: success,
    showError: error,
    showWarning: warning,
    showInfo: info
  }
}