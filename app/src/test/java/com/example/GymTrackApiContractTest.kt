package com.example

import com.example.data.api.ApiConfig
import com.example.data.repository.DefaultUGymRepository
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress

class GymTrackApiContractTest {
  private lateinit var server: HttpServer
  private lateinit var baseUrl: String
  private val recordedRequests = mutableListOf<RecordedRequest>()
  private var token: String? = "test-sanctum-token"
  private var language: String = "tg"

  private data class RecordedRequest(
    val method: String,
    val path: String,
    val query: String?,
    val authHeader: String?,
    val langHeader: String?,
    val idempotencyKey: String?,
    val body: String,
  )

  @Before
  fun setUp() {
    recordedRequests.clear()
    server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/api/v1/") { exchange ->
      handleExchange(exchange)
    }
    server.start()
    baseUrl = "http://127.0.0.1:${server.address.port}/api/v1/"
  }

  @After
  fun tearDown() {
    server.stop(0)
  }

  private fun handleExchange(exchange: HttpExchange) {
    val body = exchange.requestBody.bufferedReader().use { it.readText() }
    val req = RecordedRequest(
      method = exchange.requestMethod,
      path = exchange.requestURI.path,
      query = exchange.requestURI.rawQuery,
      authHeader = exchange.requestHeaders.getFirst("Authorization"),
      langHeader = exchange.requestHeaders.getFirst("Accept-Language"),
      idempotencyKey = exchange.requestHeaders.getFirst("Idempotency-Key"),
      body = body,
    )
    recordedRequests += req

    val (status, json) = routeResponse(req.method, req.path)
    val bytes = json.toByteArray(Charsets.UTF_8)
    exchange.responseHeaders.add("Content-Type", "application/json")
    exchange.sendResponseHeaders(status, bytes.size.toLong())
    exchange.responseBody.use { it.write(bytes) }
  }

  private fun routeResponse(method: String, path: String): Pair<Int, String> =
    when ("$method $path") {
      "GET /api/v1/health" -> 200 to """{"app":"ok","database":"ok","redis":"ok"}"""
      "POST /api/v1/auth/register" -> 201 to """{"data":{"id":7,"message":"ok"}}"""
      "POST /api/v1/auth/login" -> 200 to """{"data":{"token":"sanctum-abc"}}"""
      "POST /api/v1/auth/send-otp" -> 200 to """{"data":{"message":"sent"},"message":"sent"}"""
      "POST /api/v1/auth/verify-email" -> 200 to """{"data":{"message":"verified"},"message":"verified"}"""
      "POST /api/v1/auth/reset-password" -> 200 to """{"data":{"message":"reset"},"message":"reset"}"""
      "POST /api/v1/auth/logout" -> 200 to """{"data":{"logged_out":true}}"""
      "GET /api/v1/user" -> 200 to """{"id":7,"name":"Rustam","email":"r@mail.tj","email_verified_at":null,"phone":null,"is_phone_verified":false,"is_platform_admin":false}"""
      "POST /api/v1/client/auth/register" -> 201 to """{"data":{"id":8,"email":"c@mail.tj","phone":"+992900000001","name":"Client","birth_date":"1998-05-14","is_email_verified":false}}"""
      "GET /api/v1/client/profile" -> 200 to """{"data":{"id":8,"email":"c@mail.tj","phone":"+992900000001","name":"Client","birth_date":"1998-05-14","is_email_verified":true,"personal_data_consented_at":"2026-12-01T10:00:00+00:00"}}"""
      "DELETE /api/v1/client/profile" -> 200 to """{"data":{"status":"deleted"}}"""
      "GET /api/v1/public/gyms" -> 200 to """{"data":[{"id":"01ULIDGYM","name":"Titan","description":"desc","address":"Buhara 18","district":"Center","latitude":38.56,"longitude":68.78,"phone":"+99290","working_hours":[],"amenities":["Душ"],"photos":[],"rating_avg":4.9,"reviews_count":2}],"meta":{"page":1,"per_page":20,"total":1}}"""
      "GET /api/v1/public/gyms/01ULIDGYM" -> 200 to """{"data":{"id":"01ULIDGYM","name":"Titan","description":"desc","address":"Buhara 18","district":"Center","latitude":38.56,"longitude":68.78,"phone":"+99290","working_hours":{"mon":"07:00-23:00"},"amenities":["Душ"],"photos":[],"rating_avg":4.9,"reviews_count":2,"membership_types":[{"id":"01ULIDMT","name":"12 visits","kind":"visits","start_mode":"first_visit","price_minor":25000,"currency":"TJS","visits_count":12,"duration_days":null,"validity_days":45,"daily_limit":1,"time_from_minute":null,"time_to_minute":null,"freeze_max_days":7,"freeze_max_times":1}]}}"""
      "GET /api/v1/public/gyms/01ULIDGYM/schedule" -> 200 to """{"data":[{"id":"01ULIDSCH","title":"Yoga","starts_at":"2026-12-20T10:00:00+00:00","ends_at":"2026-12-20T11:00:00+00:00","capacity":12,"available_seats":5,"trainer":{"id":"01ULIDTR","name":"Zarina"}}],"meta":{"from_date":"2026-12-20","to_date":"2026-12-26"}}"""
      "GET /api/v1/public/gyms/01ULIDGYM/reviews" -> 200 to """{"data":[{"id":"01ULIDREV","rating":5,"comment":"Great","author_name":"Samir","created_at":"2026-12-10T10:00:00+00:00","updated_at":"2026-12-10T10:00:00+00:00"}],"meta":{"page":1,"per_page":20,"total":1}}"""
      "PUT /api/v1/client/gyms/01ULIDGYM/review" -> 200 to """{"data":{"id":"01ULIDREV","rating":5,"comment":"Updated","author_name":"Samir","created_at":"2026-12-10T10:00:00+00:00","updated_at":"2026-12-11T10:00:00+00:00"}}"""
      "GET /api/v1/client/memberships" -> 200 to """{"data":[{"id":1,"company_id":2,"client_id":3,"type_id":4,"type_name":"Unlimited","kind":"duration","status":"active","remaining_visits":null,"starts_at":"2026-12-01T00:00:00+00:00","ends_at":"2027-01-01T00:00:00+00:00","frozen_at":null,"freeze_days_used":0,"freeze_times_used":0,"is_usable":true}]}"""
      "POST /api/v1/client/membership-requests" -> 201 to """{"data":{"id":99,"company_id":2,"gym_id":5,"user_id":8,"client_id":3,"membership_type_id":4,"status":"pending","expires_at":"2026-12-20T12:00:00+00:00","created_at":"2026-12-19T12:00:00+00:00"}}"""
      "GET /api/v1/client/membership-requests" -> 200 to """{"data":[{"id":99,"company_id":2,"gym_id":5,"user_id":8,"client_id":3,"membership_type_id":4,"status":"pending","expires_at":"2026-12-20T12:00:00+00:00","created_at":"2026-12-19T12:00:00+00:00"}]}"""
      "GET /api/v1/client/purchases" -> 200 to """{"data":[{"id":55,"company_id":2,"client_id":3,"status":"completed","payment_method":"cash","total_minor":35000,"currency":"TJS","accepted_by_user_id":1,"paid_at":"2026-12-12T10:00:00+00:00","items":[{"name":"Unlimited","unit_price_minor":35000,"currency":"TJS","quantity":1,"line_total_minor":35000,"product_id":null,"membership_type_id":4,"issued_membership_id":1}]}],"meta":{"page":1,"per_page":20,"total":1}}"""
      "GET /api/v1/client/gyms/01ULIDGYM/schedule" -> 200 to """{"data":[{"id":10,"public_id":"01ULIDSCH","gym_id":5,"template_id":1,"trainer_id":2,"title":"Yoga","capacity":12,"booked_count":2,"available_seats":10,"starts_at":"2026-12-20T10:00:00+00:00","ends_at":"2026-12-20T11:00:00+00:00","status":"scheduled"}]}"""
      "POST /api/v1/client/schedule/sessions/01ULIDSCH/book" -> 201 to """{"data":{"id":20,"public_id":"01ULIDBOOK","company_id":2,"gym_id":5,"session_id":10,"client_id":3,"membership_id":1,"status":"booked","booked_at":"2026-12-19T12:00:00+00:00","cancelled_at":null}}"""
      "POST /api/v1/client/schedule/bookings/20/cancel" -> 200 to """{"data":{"id":20,"public_id":"01ULIDBOOK","company_id":2,"gym_id":5,"session_id":10,"client_id":3,"membership_id":1,"status":"cancelled","booked_at":"2026-12-19T12:00:00+00:00","cancelled_at":"2026-12-19T12:05:00+00:00"}}"""
      "GET /api/v1/client/schedule/bookings" -> 200 to """{"data":[{"id":20,"public_id":"01ULIDBOOK","company_id":2,"gym_id":5,"session_id":10,"client_id":3,"membership_id":1,"status":"booked","booked_at":"2026-12-19T12:00:00+00:00","cancelled_at":null}],"meta":{"page":1,"per_page":20,"total":1}}"""
      "GET /api/v1/client/visits/qr" -> 200 to """{"data":{"slot":123,"token":"hmac-token-xyz","ttl_seconds":60,"expires_at":"2026-12-19T12:01:00+00:00"}}"""
      "POST /api/v1/client/visits/check-in" -> {
        val body = recordedRequests.last().body
        if (body.contains("trigger-error")) {
          422 to """{"error":{"code":"DAILY_LIMIT_EXCEEDED","message":"Лимит посещений исчерпан"}}"""
        } else {
          201 to """{"data":{"id":30,"company_id":2,"gym_id":5,"client_id":3,"membership_id":1,"method":"qr","status":"completed","visited_at":"2026-12-19T12:00:00+00:00","visit_date":"2026-12-19","remaining_visits":11}}"""
        }
      }
      "GET /api/v1/client/visits" -> 200 to """{"data":[{"id":30,"company_id":2,"gym_id":5,"client_id":3,"membership_id":1,"method":"qr","status":"completed","visited_at":"2026-12-19T12:00:00+00:00","cancel_reason":null,"cancelled_at":null}],"meta":{"page":1,"per_page":20,"total":1}}"""
      "POST /api/v1/client/device-tokens" -> 200 to """{"data":{"registered":true}}"""
      "DELETE /api/v1/client/device-tokens" -> 200 to """{"data":{"unregistered":true}}"""
      "GET /api/v1/client/workouts/exercises" -> 200 to """{"data":[{"id":1,"public_id":"01EX","is_platform":true,"name":"Bench Press","muscle_group":"chest","description":null,"is_active":true}]}"""
      "POST /api/v1/client/workouts/exercises" -> 201 to """{"data":{"id":2,"public_id":"01EX2","is_platform":false,"name":"My Curl","muscle_group":"arms","description":"d","is_active":true}}"""
      "PATCH /api/v1/client/workouts/exercises/2" -> 200 to """{"data":{"id":2,"public_id":"01EX2","is_platform":false,"name":"My Curl 2","muscle_group":"arms","description":"d","is_active":true}}"""
      "GET /api/v1/client/workouts/exercises/1/progress" -> 200 to """{"data":{"exercise":{"id":1,"public_id":"01EX","is_platform":true,"name":"Bench Press","muscle_group":"chest","description":null,"is_active":true},"sessions_count":1,"best_weight_grams":80000,"total_sets":3,"total_volume_grams":1920000,"entries":[{"session_id":11,"session_public_id":"01SES","session_title":"Push","session_status":"completed","started_at":"2026-12-18T10:00:00+00:00","sets_count":3,"total_reps":24,"max_weight_grams":80000,"total_volume_grams":1920000,"sets":[{"id":1,"set_number":1,"weight_grams":80000,"reps":8,"volume_grams":640000,"performed_at":"2026-12-18T10:10:00+00:00"}]}]}}"""
      "GET /api/v1/client/workouts/library" -> 200 to """{"data":[{"id":100,"public_id":"01LIB","is_platform":true,"source_plan_id":null,"title":"Starter","description":"d","level":"beginner","is_published":true,"is_active":true,"items":[]}]}"""
      "GET /api/v1/client/workouts/library/100" -> 200 to """{"data":{"id":100,"public_id":"01LIB","is_platform":true,"source_plan_id":null,"title":"Starter","description":"d","level":"beginner","is_published":true,"is_active":true,"items":[]}}"""
      "POST /api/v1/client/workouts/library/100/copy" -> 201 to """{"data":{"id":101,"public_id":"01PLAN","is_platform":false,"source_plan_id":100,"title":"My Starter","description":"d","level":"beginner","is_published":false,"is_active":true,"items":[]}}"""
      "GET /api/v1/client/workouts/plans" -> 200 to """{"data":[{"id":101,"public_id":"01PLAN","is_platform":false,"source_plan_id":100,"title":"My Starter","description":"d","level":"beginner","is_published":false,"is_active":true,"items":[]}]}"""
      "POST /api/v1/client/workouts/plans" -> 201 to """{"data":{"id":102,"public_id":"01PLAN2","is_platform":false,"source_plan_id":null,"title":"Custom","description":null,"level":"intermediate","is_published":false,"is_active":true,"items":[]}}"""
      "GET /api/v1/client/workouts/plans/102" -> 200 to """{"data":{"id":102,"public_id":"01PLAN2","is_platform":false,"source_plan_id":null,"title":"Custom","description":null,"level":"intermediate","is_published":false,"is_active":true,"items":[]}}"""
      "PATCH /api/v1/client/workouts/plans/102" -> 200 to """{"data":{"id":102,"public_id":"01PLAN2","is_platform":false,"source_plan_id":null,"title":"Custom Updated","description":null,"level":"advanced","is_published":false,"is_active":true,"items":[]}}"""
      "DELETE /api/v1/client/workouts/plans/102" -> 200 to """{"data":null}"""
      "GET /api/v1/client/workouts/sessions" -> 200 to """{"data":[{"id":11,"public_id":"01SES","plan_id":101,"title":"Push","status":"in_progress","started_at":"2026-12-19T10:00:00+00:00","finished_at":null,"notes":null,"sets":[]}]}"""
      "POST /api/v1/client/workouts/sessions" -> 201 to """{"data":{"id":11,"public_id":"01SES","plan_id":101,"title":"Push","status":"in_progress","started_at":"2026-12-19T10:00:00+00:00","finished_at":null,"notes":null,"sets":[]}}"""
      "GET /api/v1/client/workouts/sessions/11" -> 200 to """{"data":{"id":11,"public_id":"01SES","plan_id":101,"title":"Push","status":"in_progress","started_at":"2026-12-19T10:00:00+00:00","finished_at":null,"notes":null,"sets":[]}}"""
      "POST /api/v1/client/workouts/sessions/11/sets" -> 201 to """{"data":{"id":11,"public_id":"01SES","plan_id":101,"title":"Push","status":"in_progress","started_at":"2026-12-19T10:00:00+00:00","finished_at":null,"notes":null,"sets":[{"id":1,"exercise_id":1,"exercise":null,"set_number":1,"weight_grams":80000,"reps":8,"volume_grams":640000,"performed_at":"2026-12-19T10:05:00+00:00"}]}}"""
      "POST /api/v1/client/workouts/sessions/11/complete" -> 200 to """{"data":{"id":11,"public_id":"01SES","plan_id":101,"title":"Push","status":"completed","started_at":"2026-12-19T10:00:00+00:00","finished_at":"2026-12-19T10:50:00+00:00","notes":"ok","sets":[]}}"""
      else -> 404 to """{"error":{"code":"NOT_FOUND","message":"Not found: $method $path"}}"""
    }

  @Test
  fun `all 46 gymtrack client public auth health endpoints deserialize and send expected headers`() = runBlocking {
    val repo = DefaultUGymRepository(
      tokenProvider = { token },
      languageProvider = { language },
      baseUrl = baseUrl,
    )

    // Health
    assertEquals("ok", repo.checkHealth().getOrThrow().database)

    // Auth & Identity
    assertEquals(7, repo.registerUser("u@mail.tj", null, "password123").getOrThrow())
    assertEquals("sanctum-abc", repo.login("u@mail.tj", "password123").getOrThrow())
    assertEquals("sent", repo.sendOtp("u@mail.tj").getOrThrow())
    assertTrue(repo.verifyOtp("u@mail.tj", "123456").getOrThrow())
    assertEquals("reset", repo.resetPassword("u@mail.tj", "123456", "newpass123").getOrThrow())
    assertTrue(repo.logout().isSuccess)
    assertEquals(7, repo.getAuthUser().getOrThrow().id)
    assertEquals(8, repo.registerClient("Client", "c@mail.tj", "password123", "1998-05-14", "+992900000001").getOrThrow().id)
    assertEquals("Client", repo.getProfile().fullName)
    assertTrue(repo.deleteAccount().isSuccess)

    // Public Catalog & Reviews
    val gyms = repo.getGyms(query = "Titan", amenities = listOf("Душ"))
    assertEquals(1, gyms.size)
    assertEquals("01ULIDGYM", gyms.first().id)
    val detail = repo.getGymDetail("01ULIDGYM").getOrThrow()
    assertEquals(250, detail.tariffs.first().priceTjs)
    assertEquals(1, repo.getPublicGymSchedule("01ULIDGYM").getOrThrow().size)
    assertEquals(1, repo.getPublicGymReviews("01ULIDGYM").getOrThrow().size)
    assertEquals("Updated", repo.upsertGymReview("01ULIDGYM", 5, "Updated").getOrThrow().comment)

    // Memberships, Requests & Purchases
    assertEquals(1, repo.getMembershipPasses().size)
    assertEquals(1, repo.getRawMemberships().getOrThrow().size)
    assertEquals(99, repo.submitMembershipRequest("01ULIDGYM", "01ULIDMT", "idem-req-1").getOrThrow()?.id)
    assertEquals(1, repo.getMembershipRequests().getOrThrow().size)
    assertEquals(2, repo.getReceipts().size) // 1 pending request + 1 sale

    // Schedule & Bookings
    assertEquals(1, repo.getClientGymSchedule("01ULIDGYM", "2026-12-20", "2026-12-26").getOrThrow().size)
    assertEquals(20, repo.bookGroupClass("01ULIDSCH", "idem-book-1").getOrThrow()?.id)
    assertEquals("cancelled", repo.cancelGroupClassBooking(20).getOrThrow().status)
    assertEquals(1, repo.getClientBookings().getOrThrow().size)

    // Visits & QR
    assertEquals("hmac-token-xyz", repo.getClientQr().getOrThrow().token)
    assertEquals(11, repo.checkInWithGymQr("gym-qr", 38.56, 68.78, "idem-ci-1").getOrThrow()?.remainingVisits)
    assertEquals(1, repo.getVisits().size)

    // Device Tokens (including DELETE with JSON body)
    assertTrue(repo.registerDeviceToken("fcm-token-123").getOrThrow())
    assertTrue(repo.unregisterDeviceToken("fcm-token-123").getOrThrow())

    // Workouts
    assertEquals(1, repo.getWorkoutExercises().getOrThrow().size)
    assertEquals(2, repo.createWorkoutExercise("My Curl", "arms").getOrThrow().id)
    assertEquals("My Curl 2", repo.updateWorkoutExercise(2, "My Curl 2", "arms").getOrThrow().name)
    assertEquals(80000, repo.getExerciseProgress(1).getOrThrow().bestWeightGrams)
    assertEquals(1, repo.getWorkoutLibrary().getOrThrow().size)
    assertEquals(100, repo.getWorkoutLibraryPlan(100).getOrThrow().id)
    assertEquals(101, repo.copyLibraryPlan(100, "My Starter").getOrThrow().id)
    assertEquals(1, repo.getWorkoutPlans().getOrThrow().size)
    assertEquals(102, repo.createWorkoutPlan("Custom", "intermediate").getOrThrow().id)
    assertEquals(102, repo.getWorkoutPlanDetail(102).getOrThrow().id)
    assertEquals("Custom Updated", repo.updateWorkoutPlan(102, "Custom Updated", "advanced").getOrThrow().title)
    assertTrue(repo.deleteWorkoutPlan(102).isSuccess)
    assertEquals(1, repo.getWorkoutSessions().getOrThrow().size)
    assertEquals(11, repo.startWorkoutSession(101, "Push", "idem-ws-1").getOrThrow().id)
    assertEquals(11, repo.getWorkoutSessionDetail(11).getOrThrow().id)
    val withSet = repo.logWorkoutSet(11, 1, 80, 8, "idem-set-1").getOrThrow()
    assertEquals(80000, withSet.sets.first().weightGrams)
    assertEquals("completed", repo.completeWorkoutSession(11, notes = "ok").getOrThrow().status)

    // Verify headers
    val req = recordedRequests.first { it.path == "/api/v1/client/membership-requests" && it.method == "POST" }
    assertEquals("Bearer test-sanctum-token", req.authHeader)
    assertEquals("tg", req.langHeader)
    assertEquals("idem-req-1", req.idempotencyKey)

    val delTokenReq = recordedRequests.first { it.path == "/api/v1/client/device-tokens" && it.method == "DELETE" }
    assertTrue(delTokenReq.body.contains("fcm-token-123"))

    val gymsReq = recordedRequests.first { it.path == "/api/v1/public/gyms" }
    assertNotNull(gymsReq.query)
    assertTrue(gymsReq.query!!.contains("amenities"))
  }

  @Test
  fun `parseApiError extracts GymTrack error envelope`() = runBlocking {
    val api = ApiConfig.createApiService(tokenProvider = { token }, baseUrl = baseUrl)!!
    val err = runCatching {
      api.checkInByQr(com.example.data.api.CheckInByQrRequestDto(token = "trigger-error"))
    }.exceptionOrNull()
    assertNotNull(err)
    val parsed = ApiConfig.parseApiError(err!!)
    assertEquals(422, parsed.httpCode)
    assertEquals("DAILY_LIMIT_EXCEEDED", parsed.errorCode)
    assertEquals("Лимит посещений исчерпан", parsed.message)
  }
}
