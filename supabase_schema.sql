-- DS Kundli Pro — Supabase PostgreSQL Schema
-- Powered by DS WebCraft (https://dswebcraft.pages.dev)
-- Support: dswebcraftofficial@gmail.com

-- Enable pgcrypto for UUID generation if not already enabled
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- 1. LICENSES TABLE (Single-Device Lock & Reinstall Recovery)
-- ============================================================
CREATE TABLE IF NOT EXISTS public.licenses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id TEXT NOT NULL UNIQUE,
    user_name TEXT,
    user_phone TEXT,
    license_key TEXT UNIQUE,
    plan_status TEXT NOT NULL DEFAULT 'free'
        CHECK (plan_status IN ('free', 'trial', 'pro_monthly', 'pro_yearly', 'pro_lifetime', 'revoked')),
    trial_start TIMESTAMPTZ,
    expires_at TIMESTAMPTZ,
    approved_by_admin BOOLEAN NOT NULL DEFAULT FALSE,
    payment_ref TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_licenses_device_id ON public.licenses(device_id);
CREATE INDEX IF NOT EXISTS idx_licenses_user_phone ON public.licenses(user_phone);
CREATE INDEX IF NOT EXISTS idx_licenses_license_key ON public.licenses(license_key);

-- ============================================================
-- 2. SAVED KUNDLIS TABLE (Optional Lightweight Cloud Sync)
-- ============================================================
CREATE TABLE IF NOT EXISTS public.saved_kundlis (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id TEXT NOT NULL,
    client_profile_id TEXT NOT NULL,
    name TEXT NOT NULL,
    gender TEXT NOT NULL CHECK (gender IN ('male', 'female', 'other')),
    birth_date TEXT NOT NULL,       -- YYYY-MM-DD
    birth_time TEXT NOT NULL,       -- HH:mm
    place_name TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    timezone_offset DOUBLE PRECISION NOT NULL,
    ayanamsha TEXT NOT NULL DEFAULT 'lahiri',
    metadata_json JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (device_id, client_profile_id)
);

CREATE INDEX IF NOT EXISTS idx_saved_kundlis_device_id ON public.saved_kundlis(device_id);

-- ============================================================
-- 3. AUTO-UPDATE updated_at TRIGGER
-- ============================================================
CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_licenses_updated_at ON public.licenses;
CREATE TRIGGER trg_licenses_updated_at
    BEFORE UPDATE ON public.licenses
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS trg_saved_kundlis_updated_at ON public.saved_kundlis;
CREATE TRIGGER trg_saved_kundlis_updated_at
    BEFORE UPDATE ON public.saved_kundlis
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- ============================================================
-- 4. ROW LEVEL SECURITY (RLS) POLICIES
-- ============================================================
ALTER TABLE public.licenses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.saved_kundlis ENABLE ROW LEVEL SECURITY;

-- Note: Pass custom header `x-device-id` from client REST requests,
-- or restrict mutations to service_role / Edge Functions in production.

CREATE POLICY "licenses_select_own_device"
    ON public.licenses FOR SELECT
    USING (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
        OR auth.role() = 'service_role'
    );

CREATE POLICY "licenses_insert_own_device"
    ON public.licenses FOR INSERT
    WITH CHECK (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
        AND approved_by_admin = FALSE
        AND plan_status IN ('free', 'trial')
    );

CREATE POLICY "licenses_admin_manage"
    ON public.licenses FOR ALL
    USING (auth.role() = 'service_role')
    WITH CHECK (auth.role() = 'service_role');

CREATE POLICY "saved_kundlis_select_own_device"
    ON public.saved_kundlis FOR SELECT
    USING (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
        OR auth.role() = 'service_role'
    );

CREATE POLICY "saved_kundlis_insert_own_device"
    ON public.saved_kundlis FOR INSERT
    WITH CHECK (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
    );

CREATE POLICY "saved_kundlis_update_own_device"
    ON public.saved_kundlis FOR UPDATE
    USING (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
    );

CREATE POLICY "saved_kundlis_delete_own_device"
    ON public.saved_kundlis FOR DELETE
    USING (
        device_id = current_setting('request.headers', true)::json->>'x-device-id'
    );
