import http from '@/api/http'
import {
  createFaqEntry,
  createFeedbackIssueRecord,
  readDatabase,
  sortFaqs,
  sortFeedbackIssues,
  updateDatabase,
} from '@/mock/database'
import { toLocalDateTimeValue } from '@/utils/format'
import type {
  ApiResponse,
  CreateFeedbackPayload,
  FaqEntry,
  FeedbackIssue,
  ResolveFeedbackPayload,
  ResolveFeedbackResult,
  User,
} from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'

function delay<T>(response: ApiResponse<T>, timeout = 180) {
  return new Promise<ApiResponse<T>>((resolve) => {
    window.setTimeout(() => resolve(response), timeout)
  })
}

function success<T>(data: T, message = 'ok'): ApiResponse<T> {
  return { code: 0, message, data }
}

function failure<T>(message: string, data: T, code = 400): ApiResponse<T> {
  return { code, message, data }
}

function ensureSignedInUser(user: User | null) {
  if (!user) {
    return '请先登录后再操作'
  }

  const matchedUser = readDatabase().users.find((record) => record.id === user.id)

  if (!matchedUser || matchedUser.status === 'disabled') {
    return '当前账号不可用，请重新登录'
  }

  return ''
}

async function mockListFaqs() {
  return delay(success(sortFaqs(readDatabase().faqs)))
}

async function mockListFeedbackIssues(user: User | null) {
  const userMessage = ensureSignedInUser(user)

  if (userMessage) {
    return delay(failure(userMessage, [], 401))
  }

  const issues = sortFeedbackIssues(readDatabase().feedbackIssues).filter((item) => {
    return user!.username === 'admin' ? true : item.createdById === user!.id
  })

  return delay(success(issues))
}

async function mockCreateFeedbackIssue(payload: CreateFeedbackPayload, user: User | null) {
  const userMessage = ensureSignedInUser(user)

  if (userMessage) {
    return delay(failure(userMessage, null, 401))
  }

  const content = payload.content.trim()

  if (!content) {
    return delay(failure('问题内容不能为空', null))
  }

  const createdIssue = createFeedbackIssueRecord({
    content,
    createdById: user!.id,
    createdByName: user!.username,
    createdAt: toLocalDateTimeValue(new Date()),
    status: 'pending',
  })

  updateDatabase((draft) => {
    draft.feedbackIssues.unshift(createdIssue)
  })

  return delay(success(createdIssue, '问题已提交'))
}

async function mockResolveFeedbackIssue(
  issueId: string,
  payload: ResolveFeedbackPayload,
  admin: User | null,
) {
  if (!admin || admin.username !== 'admin') {
    return delay(failure('无权限处理问题反馈', null, 403))
  }

  const reply = payload.reply.trim()

  if (!reply) {
    return delay(failure('回复内容不能为空', null))
  }

  const result = updateDatabase((draft) => {
    const matchedIssue = draft.feedbackIssues.find((item) => item.id === issueId)

    if (!matchedIssue) {
      return 'not-found' as const
    }

    if (matchedIssue.status === 'resolved') {
      return 'resolved' as const
    }

    matchedIssue.status = 'resolved'
    matchedIssue.reply = reply
    matchedIssue.repliedAt = toLocalDateTimeValue(new Date())
    matchedIssue.repliedById = admin.id
    matchedIssue.repliedByName = admin.username
    matchedIssue.addedToFaq = payload.addToFaq

    let faqEntry: FaqEntry | null = null

    if (payload.addToFaq) {
      faqEntry = createFaqEntry({
        question: matchedIssue.content,
        answer: reply,
        createdAt: matchedIssue.repliedAt,
      })
      draft.faqs.unshift(faqEntry)
    }

    return {
      issue: { ...matchedIssue },
      faqEntry,
    } satisfies ResolveFeedbackResult
  })

  if (result === 'not-found') {
    return delay(failure('问题反馈不存在', null, 404))
  }

  if (result === 'resolved') {
    return delay(failure('这条问题已经处理过了', null, 400))
  }

  return delay(success(result, '问题已处理'))
}

export async function listFaqs() {
  if (useMock) {
    return mockListFaqs()
  }

  const response = await http.get<ApiResponse<FaqEntry[]>>('/faqs')
  return response.data
}

export async function listFeedbackIssues(user: User | null) {
  if (useMock) {
    return mockListFeedbackIssues(user)
  }

  const response = await http.get<ApiResponse<FeedbackIssue[]>>('/feedback-issues')
  return response.data
}

export async function createFeedbackIssue(payload: CreateFeedbackPayload, user: User | null) {
  if (useMock) {
    return mockCreateFeedbackIssue(payload, user)
  }

  const response = await http.post<ApiResponse<FeedbackIssue>>('/feedback-issues', payload)
  return response.data
}

export async function resolveFeedbackIssue(
  issueId: string,
  payload: ResolveFeedbackPayload,
  admin: User | null,
) {
  if (useMock) {
    return mockResolveFeedbackIssue(issueId, payload, admin)
  }

  const response = await http.post<ApiResponse<ResolveFeedbackResult>>(
    `/feedback-issues/${issueId}/resolve`,
    payload,
  )
  return response.data
}
