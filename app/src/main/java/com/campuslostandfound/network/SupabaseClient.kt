package com.campuslostandfound.network

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

const val SUPABASE_URL = "https://lkkvombthzvbulbophbu.supabase.co"
const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imxra3ZvbWJ0aHp2YnVsYm9waGJ1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzMyNTU2ODcsImV4cCI6MjA4ODgzMTY4N30.fhN1w3_fNbquUrYhiem09q14GszGx2942IGKnveqnM4"

val supabaseClient = createSupabaseClient(
    supabaseUrl = SUPABASE_URL,
    supabaseKey = SUPABASE_KEY
) {
    install(Auth)
    install(Postgrest)
    install(Storage)
    install(Realtime)
}
