<template>
  <!-- 通知容器 -->
  <Teleport to="body">
    <div
      v-if="notifications.length > 0"
      class="fixed top-4 right-4 z-50 space-y-2 max-w-sm"
    >
      <TransitionGroup
        name="notification"
        tag="div"
        class="space-y-2"
      >
        <div
          v-for="notification in notifications"
          :key="notification.id"
          :class="[
            'p-4 rounded-lg shadow-lg border-l-4 transition-all duration-300',
            {
              'bg-green-50 border-green-400 text-green-800': notification.type === 'success',
              'bg-red-50 border-red-400 text-red-800': notification.type === 'error',
              'bg-yellow-50 border-yellow-400 text-yellow-800': notification.type === 'warning',
              'bg-blue-50 border-blue-400 text-blue-800': notification.type === 'info'
            }
          ]"
        >
          <!-- 关闭按钮 -->
          <div class="flex justify-between items-start">
            <div class="flex-1">
              <!-- 图标和标题 -->
              <div class="flex items-center">
                <div class="flex-shrink-0">
                  <i
                    :class="[
                      'text-lg',
                      {
                        'fas fa-check-circle text-green-400': notification.type === 'success',
                        'fas fa-exclamation-circle text-red-400': notification.type === 'error',
                        'fas fa-exclamation-triangle text-yellow-400': notification.type === 'warning',
                        'fas fa-info-circle text-blue-400': notification.type === 'info'
                      }
                    ]"
                  ></i>
                </div>
                <div class="ml-3">
                  <h4 class="font-medium">{{ notification.title }}</h4>
                  <p v-if="notification.message" class="mt-1 text-sm opacity-90">
                    {{ notification.message }}
                  </p>
                </div>
              </div>
              
              <!-- 操作按钮 -->
              <div v-if="notification.action" class="mt-3">
                <button
                  @click="notification.action.handler"
                  :class="[
                    'text-sm font-medium underline hover:no-underline focus:outline-none',
                    {
                      'text-green-700 hover:text-green-600': notification.type === 'success',
                      'text-red-700 hover:text-red-600': notification.type === 'error',
                      'text-yellow-700 hover:text-yellow-600': notification.type === 'warning',
                      'text-blue-700 hover:text-blue-600': notification.type === 'info'
                    }
                  ]"
                >
                  {{ notification.action.label }}
                </button>
              </div>
            </div>
            
            <!-- 关闭按钮 -->
            <button
              @click="remove(notification.id)"
              class="flex-shrink-0 ml-4 text-gray-400 hover:text-gray-600 focus:outline-none"
            >
              <i class="fas fa-times"></i>
            </button>
          </div>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { useNotification } from '@/composables/useNotification'

const { notifications, remove } = useNotification()
</script>

<style scoped>
.notification-enter-active,
.notification-leave-active {
  transition: all 0.3s ease;
}

.notification-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.notification-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

.notification-move {
  transition: transform 0.3s ease;
}
</style>