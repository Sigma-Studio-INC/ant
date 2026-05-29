package com.example.infra.Auth

import com.example.domain.Auth.Interface.IConsumedJtiRepository
import org.jooq.Configuration
import org.jooq.impl.DSL
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

class PostgresConsumedJtiRepository : IConsumedJtiRepository {
    override fun consume(cfg: Configuration, jti: String, sub: String, expiresAt: Instant) {
            DSL.using(cfg)
                .insertInto(
                    DSL.table("consumed_ugs_jti"),
                    DSL.field("jti", String::class.java),
                    DSL.field("sub", String::class.java),
                    DSL.field("expires_at", OffsetDateTime::class.java)
                )
                .values(jti, sub, OffsetDateTime.ofInstant(expiresAt, ZoneOffset.UTC))
                .execute()
    }
}

