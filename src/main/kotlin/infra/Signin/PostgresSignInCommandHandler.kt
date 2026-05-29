package com.example.infra.Signin

import com.example.domain.User.Command.SignInUserCommand
import com.example.domain.User.Interface.ISignInCommandHandler
import com.example.domain.User.Result.SignInUserResult
import com.example.infra.Auth.UuidV7Generator
import com.example.infra.User.NicknameGenerator
import org.jooq.Configuration
import org.jooq.impl.DSL
import java.util.UUID

private const val PROVIDER_UNITY_UGS = "unity_ugs"

class PostgresSignInCommandHandler(
    private val uuidV7Generator: UuidV7Generator,
    private val nicknameGenerator: NicknameGenerator,
) : ISignInCommandHandler {
    override fun execute(cfg: Configuration, command: SignInUserCommand): SignInUserResult {
        val ctx = DSL.using(cfg)

        val identitiesTable = DSL.table("user_identities")
        val profilesTable = DSL.table("user_profiles")
        val usersTable = DSL.table("users")

        val providerF = DSL.field("provider", String::class.java)
        val providerSubjectF = DSL.field("provider_subject", String::class.java)
        val userIdF = DSL.field("user_id", UUID::class.java)
        val idF = DSL.field("id", UUID::class.java)
        val nicknameF = DSL.field("nickname", String::class.java)

        val existingUserId = ctx
            .select(userIdF)
            .from(identitiesTable)
            .where(providerF.eq(PROVIDER_UNITY_UGS).and(providerSubjectF.eq(command.ugsSub)))
            .fetchOne()
            ?.get(userIdF)

        if (existingUserId != null) {
            val nickname = ctx
                .select(nicknameF)
                .from(profilesTable)
                .where(userIdF.eq(existingUserId))
                .fetchOne()!!
                .get(nicknameF)

            return SignInUserResult(userId = existingUserId, nickname = nickname, isNew = false)
        }

        val newUserId = uuidV7Generator.next()
        val nickname = nicknameGenerator.fromUgsSub(command.ugsSub)

        ctx.insertInto(usersTable)
            .set(idF, newUserId)
            .execute()

        ctx.insertInto(identitiesTable)
            .set(providerF, PROVIDER_UNITY_UGS)
            .set(providerSubjectF, command.ugsSub)
            .set(userIdF, newUserId)
            .execute()

        ctx.insertInto(profilesTable)
            .set(userIdF, newUserId)
            .set(nicknameF, nickname)
            .execute()

        return SignInUserResult(userId = newUserId, nickname = nickname, isNew = true)
    }
}
