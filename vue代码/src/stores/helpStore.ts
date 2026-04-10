import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as helpApi from '@/api/help'
import type {
  CreateFeedbackPayload,
  FaqEntry,
  FeedbackIssue,
  ResolveFeedbackPayload,
} from '@/types'
import { useUserStore } from '@/stores/userStore'

export const useHelpStore = defineStore('help', () => {
  const faqs = ref<FaqEntry[]>([])
  const issues = ref<FeedbackIssue[]>([])
  const loading = ref(false)

  const pendingIssues = computed(() => issues.value.filter((item) => item.status === 'pending'))
  const resolvedIssues = computed(() => issues.value.filter((item) => item.status === 'resolved'))

  async function fetchFaqs() {
    loading.value = true

    try {
      const response = await helpApi.listFaqs()

      if (response.code !== 0) {
        throw new Error(response.message)
      }

      faqs.value = response.data
      return response.data
    } finally {
      loading.value = false
    }
  }

  async function fetchIssues() {
    const userStore = useUserStore()
    const response = await helpApi.listFeedbackIssues(userStore.currentUser)

    if (response.code !== 0) {
      throw new Error(response.message)
    }

    issues.value = response.data
    return response.data
  }

  async function submitIssue(payload: CreateFeedbackPayload) {
    const userStore = useUserStore()
    const response = await helpApi.createFeedbackIssue(payload, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    issues.value.unshift(response.data)
    return response.data
  }

  async function resolveIssue(issueId: string, payload: ResolveFeedbackPayload) {
    const userStore = useUserStore()
    const response = await helpApi.resolveFeedbackIssue(issueId, payload, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    const index = issues.value.findIndex((item) => item.id === issueId)

    if (index >= 0) {
      issues.value.splice(index, 1, response.data.issue)
    } else {
      issues.value.unshift(response.data.issue)
    }

    if (response.data.faqEntry) {
      faqs.value.unshift(response.data.faqEntry)
    }

    return response.data
  }

  return {
    faqs,
    issues,
    loading,
    pendingIssues,
    resolvedIssues,
    fetchFaqs,
    fetchIssues,
    submitIssue,
    resolveIssue,
  }
})
