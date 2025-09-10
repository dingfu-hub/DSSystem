<template>
  <div class="form-field">
    <label v-if="label" class="form-label">{{ label }}</label>
    <el-input
      :model-value="modelValue"
      :type="type"
      :placeholder="placeholder"
      :class="{ 'error': error }"
      @input="$emit('update:modelValue', $event)"
      @blur="$emit('blur')"
    />
    <div v-if="error" class="error-message">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  modelValue?: string
  label?: string
  type?: string
  placeholder?: string
  error?: string
  required?: boolean
}

defineProps<Props>()
defineEmits<{
  'update:modelValue': [value: string]
  blur: []
}>()
</script>

<style scoped>
.form-field {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  margin-bottom: 4px;
  font-weight: 500;
  color: #333;
}

.error-message {
  margin-top: 4px;
  color: #f56c6c;
  font-size: 12px;
}

.error {
  border-color: #f56c6c;
}
</style>