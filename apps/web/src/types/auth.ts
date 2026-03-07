export interface ApiResponse<T> {
  code: string
  message: string
  data: T
  traceId: string
}

export interface CurrentOrg {
  id: number
  code: string
  name: string
}

export interface LoginRequest {
  orgCode: string
  username: string
  password: string
}

export interface LoginResponseData {
  accessToken: string
  tokenType: 'Bearer'
  sessionId: string
  expiresAt: string
  currentOrg: CurrentOrg
}

export interface CurrentUserSummary {
  id: number
  username: string
  displayName: string
  status: string
}

export interface AuthSessionSummary {
  sessionId: string
  issuedAt: string
  absoluteExpireAt: string
}

export interface AuthMeData {
  user: CurrentUserSummary
  currentOrg: CurrentOrg
  roleCodes: string[]
  session: AuthSessionSummary
  permissionVersion: string
}

export interface MenuNode {
  menuKey: string
  title: string
  icon?: string
  routeName?: string
  pageKey?: string
  pagePermCode?: string
  children?: MenuNode[]
}

export interface PermissionGrants {
  pagePermCodes: string[]
  actionPermCodes: string[]
  fieldRules: Record<string, string>
  dataScopes: Record<string, string>
}

export interface MenuSnapshotData {
  permissionVersion: string
  defaultRoute: string
  menus: MenuNode[]
  grants: PermissionGrants
}
