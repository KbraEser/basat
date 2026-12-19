// Mirrors the auth-service DTOs one to one, so a renamed field breaks the build instead of the page.

export type Role = 'ADMIN' | 'ENERGY_MANAGER' | 'VIEWER'

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  userId: string
  tenantId: string
  role: Role
}

export interface RegisterRequest {
  companyName: string
  fullName: string
  email: string
  password: string
}

export interface RegisterResponse {
  tenantId: string
  userId: string
  email: string
  role: Role
}

// GET /api/users/me
export interface UserProfile {
  userId: string
  tenantId: string
  companyName: string
  email: string
  fullName: string
  role: Role
}
export const roleLabels: Record<Role, string> = {
  ADMIN: 'Yönetici',
  ENERGY_MANAGER: 'Enerji yöneticisi',
  VIEWER: 'İzleyici',
}

// What each role may do; mirrors the @PreAuthorize rules in monitoring-service.
export const rolePermissions: Record<Role, string[]> = {
  ADMIN: ['Panoyu ve canlı tüketimi görüntüleme', 'Tesis ve sayaç ekleme, düzenleme, silme', 'Şirkete kullanıcı davet etme (yakında)'],
  ENERGY_MANAGER: ['Panoyu ve canlı tüketimi görüntüleme', 'Tesis ve sayaç ekleme, düzenleme, silme'],
  VIEWER: ['Panoyu ve canlı tüketimi görüntüleme'],
}
