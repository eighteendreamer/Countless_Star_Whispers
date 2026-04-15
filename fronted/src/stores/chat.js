import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useChatStore = defineStore('chat', () => {
  const sessions = ref([])
  const currentSession = ref(null)
  const messages = ref([])
  const roles = ref([])
  const currentRole = ref(null)

  const setCurrentSession = (session) => {
    currentSession.value = session
  }

  const setSessions = (list) => {
    sessions.value = list
  }

  const setMessages = (list) => {
    messages.value = list
  }

  const addMessage = (message) => {
    messages.value.push(message)
  }

  const setRoles = (list) => {
    roles.value = list
  }

  const setCurrentRole = (role) => {
    currentRole.value = role
  }

  return {
    sessions,
    currentSession,
    messages,
    roles,
    currentRole,
    setCurrentSession,
    setSessions,
    setMessages,
    addMessage,
    setRoles,
    setCurrentRole
  }
})
