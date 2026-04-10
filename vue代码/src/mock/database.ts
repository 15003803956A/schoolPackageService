import type {
  AppNotification,
  FaqEntry,
  FeedbackIssue,
  Statistics,
  Task,
  User,
  UserRecord,
} from '@/types'
import { toLocalDateTimeValue } from '@/utils/format'
import { STORAGE_KEYS } from '@/utils/storage'

interface MockDatabase {
  users: UserRecord[]
  tasks: Task[]
  notifications: AppNotification[]
  faqs: FaqEntry[]
  feedbackIssues: FeedbackIssue[]
}

const SYSTEM_ADMIN_ID = 'user_system_admin'

function clone<T>(value: T): T {
  return JSON.parse(JSON.stringify(value)) as T
}

function createId(prefix: string) {
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`
}

function sanitizeUser(user: UserRecord): User {
  const { password: _password, ...safeUser } = user
  return safeUser
}

function createSystemAdmin(createdAt: string): UserRecord {
  return {
    id: SYSTEM_ADMIN_ID,
    username: 'admin',
    email: 'admin@campus.test',
    password: 'campusadmin123',
    status: 'active',
    createdAt,
  }
}

function seedUsers(): UserRecord[] {
  const createdAt = toLocalDateTimeValue(new Date())

  return [
    createSystemAdmin(createdAt),
    {
      id: 'user_demo_xiaoming',
      username: 'xiaoming',
      email: 'xiaoming@campus.test',
      password: 'campus123',
      status: 'active',
      createdAt,
    },
    {
      id: 'user_demo_xiaohong',
      username: 'xiaohong',
      email: 'xiaohong@campus.test',
      password: 'campus123',
      status: 'active',
      createdAt,
    },
  ]
}

function ensureSystemUsers(database: MockDatabase) {
  if (database.users.some((user) => user.username === 'admin')) {
    return false
  }

  const createdAt = toLocalDateTimeValue(new Date())
  database.users.unshift(createSystemAdmin(createdAt))
  return true
}

function ensureNotifications(database: MockDatabase) {
  if (Array.isArray(database.notifications)) {
    return false
  }

  database.notifications = seedNotifications(database.users)
  return true
}

function ensureFaqs(database: MockDatabase) {
  if (Array.isArray(database.faqs)) {
    return false
  }

  database.faqs = seedFaqs()
  return true
}

function ensureFeedbackIssues(database: MockDatabase) {
  if (Array.isArray(database.feedbackIssues)) {
    return false
  }

  database.feedbackIssues = seedFeedbackIssues(database.users)
  return true
}

function ensureTaskPickupCodes(database: MockDatabase) {
  let updated = false

  database.tasks.forEach((task) => {
    if (typeof task.pickupCode !== 'string' || !task.pickupCode.trim()) {
      task.pickupCode = '未填写'
      updated = true
    }
  })

  return updated
}

function seedTasks(users: UserRecord[]): Task[] {
  const [xiaoming, xiaohong] = users
  const now = Date.now()

  return [
    {
      id: 'task_open_library',
      title: '图书馆门口顺路代取',
      pickupLocation: '东区菜鸟驿站 3 号架',
      pickupCode: 'XM3286',
      deliveryLocation: '图书馆北门自习区',
      contact: '微信：xm-campus',
      deadline: toLocalDateTimeValue(new Date(now + 4 * 3_600_000)),
      reward: 6,
      description: '今天下午上课前想拿到快递，文件袋不重。',
      status: 'open',
      publisherId: xiaoming.id,
      publisherName: xiaoming.username,
      createdAt: toLocalDateTimeValue(new Date(now - 2 * 3_600_000)),
      updatedAt: toLocalDateTimeValue(new Date(now - 2 * 3_600_000)),
    },
    {
      id: 'task_claimed_dorm',
      title: '宿舍楼下急需取件',
      pickupLocation: '南门丰巢柜 A12',
      pickupCode: 'NH5512',
      deliveryLocation: '5 号宿舍楼一层大厅',
      contact: '电话：13800008888',
      deadline: toLocalDateTimeValue(new Date(now + 8 * 3_600_000)),
      reward: 8,
      description: '箱子比较轻，晚上 8 点前送到即可。',
      status: 'claimed',
      publisherId: xiaohong.id,
      publisherName: xiaohong.username,
      assigneeId: xiaoming.id,
      assigneeName: xiaoming.username,
      createdAt: toLocalDateTimeValue(new Date(now - 5 * 3_600_000)),
      updatedAt: toLocalDateTimeValue(new Date(now - 1 * 3_600_000)),
    },
    {
      id: 'task_completed_lab',
      title: '实验楼资料包配送',
      pickupLocation: '西区快递服务中心',
      pickupCode: 'LAB904',
      deliveryLocation: '创新实验楼 402',
      contact: 'QQ：24567890',
      deadline: toLocalDateTimeValue(new Date(now - 10 * 3_600_000)),
      reward: 10,
      description: '已经送达，作为完成流程示例保留。',
      status: 'completed',
      publisherId: xiaohong.id,
      publisherName: xiaohong.username,
      assigneeId: xiaoming.id,
      assigneeName: xiaoming.username,
      createdAt: toLocalDateTimeValue(new Date(now - 24 * 3_600_000)),
      updatedAt: toLocalDateTimeValue(new Date(now - 10 * 3_600_000)),
      completedAt: toLocalDateTimeValue(new Date(now - 10 * 3_600_000)),
    },
  ]
}

function seedNotifications(users: UserRecord[]): AppNotification[] {
  const adminUser = users.find((user) => user.username === 'admin')
  const now = Date.now()

  if (!adminUser) {
    return []
  }

  return [
    {
      id: 'notice_welcome',
      content: '欢迎使用校园快递代取平台，发布任务前请确认取件地点和送达地点填写完整。',
      publishAt: toLocalDateTimeValue(new Date(now - 2 * 3_600_000)),
      createdById: adminUser.id,
      createdByName: adminUser.username,
    },
    {
      id: 'notice_records',
      content: '任务完成后可在“我的任务”中继续查看历史记录，请及时关注平台通知。',
      publishAt: toLocalDateTimeValue(new Date(now - 30 * 60_000)),
      createdById: adminUser.id,
      createdByName: adminUser.username,
    },
  ]
}

function seedFaqs(): FaqEntry[] {
  const now = Date.now()

  return [
    createFaqEntry({
      question: '发布后多久会有人接单？',
      answer: '这和时间段、点位位置以及任务描述清晰度有关。中午和傍晚通常更容易被顺路接取。',
      createdAt: toLocalDateTimeValue(new Date(now - 4 * 3_600_000)),
    }),
    createFaqEntry({
      question: '我发布错了任务怎么办？',
      answer: '如果任务还处于待接取状态，你可以在“我的任务”或任务详情页直接删除这条任务。',
      createdAt: toLocalDateTimeValue(new Date(now - 3 * 3_600_000)),
    }),
    createFaqEntry({
      question: '任务完成后为什么还保留记录？',
      answer: '已完成任务会保留在历史记录里，方便发布者和接单者后续查看信息和互助轨迹。',
      createdAt: toLocalDateTimeValue(new Date(now - 2 * 3_600_000)),
    }),
    createFaqEntry({
      question: '为什么一定要填写取件码？',
      answer: '取件码是线下取件的关键字段，补全后可以减少来回确认，也能提高接单效率。',
      createdAt: toLocalDateTimeValue(new Date(now - 1 * 3_600_000)),
    }),
  ]
}

function seedFeedbackIssues(users: UserRecord[]): FeedbackIssue[] {
  const xiaoming = users.find((user) => user.username === 'xiaoming')
  const xiaohong = users.find((user) => user.username === 'xiaohong')
  const adminUser = users.find((user) => user.username === 'admin')
  const now = Date.now()

  if (!xiaoming || !xiaohong || !adminUser) {
    return []
  }

  return [
    createFeedbackIssueRecord({
      content: '如果后续可以支持按宿舍楼筛选任务，会更方便找顺路单。',
      createdById: xiaoming.id,
      createdByName: xiaoming.username,
      createdAt: toLocalDateTimeValue(new Date(now - 70 * 60_000)),
      status: 'pending',
    }),
    createFeedbackIssueRecord({
      content: '能不能在任务详情里更明显地展示取件码？',
      createdById: xiaohong.id,
      createdByName: xiaohong.username,
      createdAt: toLocalDateTimeValue(new Date(now - 5 * 3_600_000)),
      status: 'resolved',
      reply: '已经在任务信息区域加入取件码字段展示，后续也会继续优化视觉层级。',
      repliedAt: toLocalDateTimeValue(new Date(now - 4 * 3_600_000)),
      repliedById: adminUser.id,
      repliedByName: adminUser.username,
      addedToFaq: true,
    }),
  ]
}

function createSeedDatabase(): MockDatabase {
  const users = seedUsers()

  return {
    users,
    tasks: seedTasks(users),
    notifications: seedNotifications(users),
    faqs: seedFaqs(),
    feedbackIssues: seedFeedbackIssues(users),
  }
}

export function readDatabase() {
  const raw = localStorage.getItem(STORAGE_KEYS.database)

  if (!raw) {
    const seed = createSeedDatabase()
    writeDatabase(seed)
    return seed
  }

  try {
    const parsed = JSON.parse(raw) as MockDatabase

    if (!Array.isArray(parsed.users) || !Array.isArray(parsed.tasks)) {
      throw new Error('Database shape mismatch')
    }

    const usersUpdated = ensureSystemUsers(parsed)
    const notificationsUpdated = ensureNotifications(parsed)
    const faqUpdated = ensureFaqs(parsed)
    const feedbackUpdated = ensureFeedbackIssues(parsed)
    const tasksUpdated = ensureTaskPickupCodes(parsed)

    if (usersUpdated || notificationsUpdated || faqUpdated || feedbackUpdated || tasksUpdated) {
      writeDatabase(parsed)
    }

    return parsed
  } catch {
    const seed = createSeedDatabase()
    writeDatabase(seed)
    return seed
  }
}

export function writeDatabase(database: MockDatabase) {
  localStorage.setItem(STORAGE_KEYS.database, JSON.stringify(database))
}

export function updateDatabase<T>(updater: (database: MockDatabase) => T) {
  const database = clone(readDatabase())
  const result = updater(database)
  writeDatabase(database)
  return result
}

export function createToken(userId: string) {
  return `mock-token:${userId}:${Date.now()}`
}

export function getUserIdFromToken(token: string) {
  const parts = token.split(':')
  return parts.length >= 3 ? parts[1] : ''
}

export function getSafeUsers() {
  return readDatabase().users.map(sanitizeUser)
}

export function getStatisticsSnapshot(): Statistics {
  const database = readDatabase()

  return {
    totalTasks: database.tasks.length,
    openTasks: database.tasks.filter((task) => task.status === 'open').length,
    claimedTasks: database.tasks.filter((task) => task.status === 'claimed').length,
    completedTasks: database.tasks.filter((task) => task.status === 'completed').length,
    totalUsers: database.users.length,
    activeUsers: database.users.filter((user) => user.status === 'active').length,
    disabledUsers: database.users.filter((user) => user.status === 'disabled').length,
  }
}

export function createTaskRecord(task: Omit<Task, 'id' | 'createdAt' | 'updatedAt'>): Task {
  const timestamp = toLocalDateTimeValue(new Date())

  return {
    ...task,
    id: createId('task'),
    createdAt: timestamp,
    updatedAt: timestamp,
  }
}

export function createUserRecord(user: Omit<UserRecord, 'id' | 'createdAt'>): UserRecord {
  return {
    ...user,
    id: createId('user'),
    createdAt: toLocalDateTimeValue(new Date()),
  }
}

export function createNotificationRecord(
  notification: Omit<AppNotification, 'id'>,
): AppNotification {
  return {
    ...notification,
    id: createId('notice'),
  }
}

export function createFaqEntry(faq: Omit<FaqEntry, 'id'>): FaqEntry {
  return {
    ...faq,
    id: createId('faq'),
  }
}

export function createFeedbackIssueRecord(
  issue: Omit<FeedbackIssue, 'id'>,
): FeedbackIssue {
  return {
    ...issue,
    id: createId('feedback'),
  }
}

export function sortTasks(tasks: Task[]) {
  return [...tasks].sort((left, right) => {
    return new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
  })
}

export function sortNotifications(notifications: AppNotification[]) {
  return [...notifications].sort((left, right) => {
    return new Date(right.publishAt).getTime() - new Date(left.publishAt).getTime()
  })
}

export function sortFaqs(faqs: FaqEntry[]) {
  return [...faqs].sort((left, right) => {
    return new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
  })
}

export function sortFeedbackIssues(issues: FeedbackIssue[]) {
  return [...issues].sort((left, right) => {
    return new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
  })
}

export { sanitizeUser }
