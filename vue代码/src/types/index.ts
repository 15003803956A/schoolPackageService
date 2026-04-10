export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export type UserStatus = 'active' | 'disabled'
export type TaskStatus = 'open' | 'claimed' | 'completed'

export interface User {
  id: string
  username: string
  email: string
  status: UserStatus
  createdAt: string
}

export interface UserRecord extends User {
  password: string
}

export interface AuthSession {
  token: string
  user: User
}

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload {
  username: string
  email: string
  password: string
}

export interface UpdateProfilePayload {
  username: string
  email: string
  password?: string
}

export interface AppNotification {
  id: string
  content: string
  publishAt: string
  createdById: string
  createdByName: string
}

export interface CreateNotificationPayload {
  content: string
  publishAt: string
}

export interface FaqEntry {
  id: string
  question: string
  answer: string
  createdAt: string
}

export type FeedbackIssueStatus = 'pending' | 'resolved'

export interface FeedbackIssue {
  id: string
  content: string
  createdById: string
  createdByName: string
  createdAt: string
  status: FeedbackIssueStatus
  reply?: string
  repliedAt?: string
  repliedById?: string
  repliedByName?: string
  addedToFaq?: boolean
}

export interface CreateFeedbackPayload {
  content: string
}

export interface ResolveFeedbackPayload {
  reply: string
  addToFaq: boolean
}

export interface ResolveFeedbackResult {
  issue: FeedbackIssue
  faqEntry?: FaqEntry | null
}

export interface Task {
  id: string
  title: string
  pickupLocation: string
  pickupCode: string
  deliveryLocation: string
  contact: string
  deadline: string
  reward: number
  description: string
  status: TaskStatus
  publisherId: string
  publisherName: string
  assigneeId?: string
  assigneeName?: string
  createdAt: string
  updatedAt: string
  completedAt?: string
}

export interface CreateTaskPayload {
  title: string
  pickupLocation: string
  pickupCode: string
  deliveryLocation: string
  contact: string
  deadline: string
  reward: number
  description: string
}

export type UpdateTaskPayload = Partial<CreateTaskPayload>

export interface Statistics {
  totalTasks: number
  openTasks: number
  claimedTasks: number
  completedTasks: number
  totalUsers: number
  activeUsers: number
  disabledUsers: number
}

export const TASK_STATUS_LABELS: Record<TaskStatus, string> = {
  open: '待接单',
  claimed: '进行中',
  completed: '已完成',
}

export const USER_STATUS_LABELS: Record<UserStatus, string> = {
  active: '正常',
  disabled: '已停用',
}
