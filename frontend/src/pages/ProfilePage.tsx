import { Building2, Check, Mail, ShieldCheck } from 'lucide-react'
import { PageHeader } from '@/components/common/PageHeader'
import { SectionLabel } from '@/components/common/SectionLabel'
import { StatusPill } from '@/components/common/StatusPill'
import { Skeleton } from '@/components/ui/skeleton'
import { useCurrentUser } from '@/hooks/useCurrentUser'
import { initials } from '@/lib/format'
import { roleLabels, rolePermissions } from '@/types/auth'

export function ProfilePage() {
  const { data: user, isError } = useCurrentUser()

  return (
    <div className="flex flex-col gap-6 p-6">
      <PageHeader title="Profil" description="Hesap bilgileriniz ve yetkileriniz." />

      {isError && (
        <p role="alert" className="rounded-lg bg-destructive/15 px-3 py-2 text-sm">
          Profil bilgileri alınamadı. Lütfen sayfayı yenileyin.
        </p>
      )}

      {user ? (
        <div className="grid gap-6 lg:grid-cols-[2fr_3fr]">
          <section className="glass-card flex flex-col gap-5 rounded-xl p-5">
            <div className="flex items-center gap-4">
              <span className="flex size-14 shrink-0 items-center justify-center rounded-xl bg-primary text-lg font-semibold text-primary-foreground">
                {initials(user.fullName)}
              </span>
              <div className="grid min-w-0 gap-1">
                <p className="truncate text-lg font-semibold">{user.fullName}</p>
                <StatusPill status="success" className="w-fit">
                  {roleLabels[user.role]}
                </StatusPill>
              </div>
            </div>

            <dl className="grid gap-3 text-sm">
              <div className="flex items-center gap-3">
                <Mail className="size-4 shrink-0 text-muted-foreground" aria-hidden="true" />
                <dt className="sr-only">E-posta</dt>
                <dd className="truncate">{user.email}</dd>
              </div>
              <div className="flex items-center gap-3">
                <Building2 className="size-4 shrink-0 text-muted-foreground" aria-hidden="true" />
                <dt className="sr-only">Şirket</dt>
                <dd className="truncate">{user.companyName}</dd>
              </div>
            </dl>
          </section>

          <section className="glass-card flex flex-col gap-4 rounded-xl p-5">
            <div className="flex items-center gap-2">
              <ShieldCheck className="size-4 text-success" aria-hidden="true" />
              <SectionLabel>Yetkileriniz</SectionLabel>
            </div>
            <ul className="grid gap-2 text-sm">
              {rolePermissions[user.role].map((permission) => (
                <li key={permission} className="flex items-start gap-2">
                  <Check className="mt-0.5 size-4 shrink-0 text-success" aria-hidden="true" />
                  {permission}
                </li>
              ))}
            </ul>
            <p className="text-xs text-muted-foreground">
              Yetkiler rolünüze göre sunucuda kontrol edilir. Rol değişikliği için şirket yöneticinize başvurun.
            </p>
          </section>
        </div>
      ) : (
        !isError && <Skeleton className="h-48 w-full" />
      )}
    </div>
  )
}
