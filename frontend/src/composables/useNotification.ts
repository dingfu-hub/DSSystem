import { ref, reactive } from 'vue'

export interface Notification {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  message?: string
  duration?: number
  action?: {
    label: string
    handler: () => void
  }
}

const notifications = ref<Notification[]>([])

let notificationId = 0

export function useNotification() {
  const show = (notification: Omit<Notification, 'id'>) => {
    const id = `notification-${++notificationId}`
    const newNotification: Notification = {
      id,
      duration: 5000,
      ...notification
    }
    
    notifications.value.push(newNotification)
    
    // 自动移除通知
    if (newNotification.duration && newNotification.duration > 0) {
      setTimeout(() => {
        remove(id)
      }, newNotification.duration)
    }
    
    return id
  }
  
  const remove = (id: string) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index > -1) {
      notifications.value.splice(index, 1)
    }
  }
  
  const clear = () => {
    notifications.value = []
  }
  
  const success = (title: string, message?: string, options?: Partial<Notification>) => {
    return show({ type: 'success', title, message, ...options })
  }
  
  const error = (title: string, message?: string, options?: Partial<Notification>) => {
    return show({ type: 'error', title, message, duration: 7000, ...options })
  }
  
  const warning = (title: string, message?: string, options?: Partial<Notification>) => {
    return show({ type: 'warning', title, message, ...options })
  }
  
  const info = (title: string, message?: string, options?: Partial<Notification>) => {
    return show({ type: 'info', title, message, ...options })
  }
  
  return {
    notifications: notifications.value,
    show,
    remove,
    clear,
    success,
    error,
    warning,
    info
  }
}