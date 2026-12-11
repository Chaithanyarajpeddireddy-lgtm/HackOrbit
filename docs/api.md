# HackOrbit — REST API Contract

**Version:** 2.0 | **Base path:** `/api/v1`

This is the canonical API contract. Frontend, backend, agents and tests must use these exact paths. Update this file before changing an endpoint.

## 1. Conventions
- JSON bodies; UUID identifiers; UTC ISO-8601 timestamps.
- Protected routes use `Authorization: Bearer <JWT>`.
- Admin routes require `ADMIN`.
- Internal scheduler routes use `X-HackOrbit-Scheduler-Token`.
- Long-running tasks return `202 Accepted` with job/report ID.
- Pagination: `page` (0-based), `size`, optional `sort`.

Success:
```json
{"success":true,"message":"OK","data":{},"timestamp":"2026-12-11T10:00:00Z"}
```
Error:
```json
{"success":false,"message":"Invalid request","errorCode":"VALIDATION_ERROR","details":[],"timestamp":"2026-12-11T10:00:00Z"}
```

## 2. Health and authentication
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/health` | Public | Liveness/readiness |
| POST | `/auth/register` | Public | Register |
| POST | `/auth/login` | Public | Login |
| POST | `/auth/refresh` | Refresh token | Refresh |
| GET | `/auth/me` | User | Current user |

Register: `{"name":"A User","email":"a@example.com","password":"strong-password"}`
Login: `{"email":"a@example.com","password":"strong-password"}`

## 3. Opportunities, hackathons, conferences, competitions & globe
*(Shared `Opportunity` model with `eventType` in `HACKATHON`, `CONFERENCE`, `COMPETITION`. `/hackathons*`, `/conferences*`, and `/competitions*` map cleanly to their respective types.)*

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/opportunities` | Public | Filtered opportunity list (all types) |
| GET | `/opportunities/{id}` | Public | Opportunity details |
| GET | `/opportunities/{id}/calendar` | Public | Export `.ics` / calendar metadata (`Add to Calendar`) |
| GET | `/hackathons` | Public | Filtered hackathon list |
| GET | `/hackathons/{id}` | Public | Hackathon details |
| GET | `/hackathons/{id}/sources` | Public | Provenance |
| GET | `/hackathons/{id}/history` | Public | Change history |
| GET | `/hackathons/{id}/organizations` | Public | Organizer/sponsor/partner links |
| GET | `/hackathons/{id}/people` | Public | Judges/mentors |
| GET | `/hackathons/{id}/problems` | Public | Official challenges |
| GET | `/hackathons/upcoming` | Public | Upcoming hackathons |
| GET | `/hackathons/recently-updated` | Public | Changed hackathons |
| GET | `/hackathons/matches` | User | Personalized matches (skills, eligibility, interests, location) |
| GET | `/conferences` | Public | Filtered conference list |
| GET | `/conferences/{id}` | Public | Conference details |
| GET | `/competitions` | Public | Filtered competition list |
| GET | `/competitions/{id}` | Public | Competition details |
| POST | `/competitions/{id}/register` | User | Register/apply for competition |
| GET | `/explore/globe` | Public | Globe marker data |
| GET | `/explore/filters` | Public | Filter facets |

`GET /opportunities` & `GET /hackathons` parameters: `q,eventType,country,region,location,mode,category,skill,eligibility,registrationStatus,eventStatus,from,to,minPrize,maxPrize,sourceId,page,size,sort`.

Globe response:
```json
{
  "physicalEvents":[
    {"eventId":"uuid","eventType":"HACKATHON","title":"Campus Hack","latitude":16.5062,"longitude":80.648,"mode":"IN_PERSON","countryCode":"IN","eventStatus":"UPCOMING","registrationStatus":"OPEN","category":"AI"}
  ],
  "onlineEvents":[{"eventId":"uuid","eventType":"HACKATHON","title":"Global Online Challenge","mode":"ONLINE","eventStatus":"UPCOMING"}],
  "unlocatedEvents":[{"eventId":"uuid","eventType":"CONFERENCE","title":"Event with unknown venue","mode":"HYBRID"}],
  "resultCount":3,
  "filtersApplied":{"country":null,"mode":null,"eventType":null}
}
```
Only verified physical coordinates appear as globe markers. Never assign fake coordinates to online or unlocated events.

Event summary fields: `id,eventType,title,description,category,officialUrl,registrationUrl,eventStatus,registrationStatus,participationMode,countryCode,countryName,city,latitude,longitude,coordinatesVerified,registrationDeadline,eventStart,eventEnd,prizeAmount,prizeCurrency,lastVerifiedAt,verificationStatus`.

## 4. User profile, skills, activity, registrations & certificates
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/users/me` | User | Current profile (personal info, bio, avatar, location, interests, skills) |
| PATCH | `/users/me` | User | Update personal info, bio, avatar, location, interests |
| GET | `/users/me/preferences` | User | Get saved preferences |
| PATCH | `/users/me/preferences` | User | Update preferences |
| GET | `/skills` | Public | Search/list canonical skills catalog |
| GET | `/users/me/skills` | User | List user's skills |
| POST | `/users/me/skills` | User | Attach/add skill to profile |
| DELETE | `/users/me/skills/{skillId}` | User | Remove skill from profile |
| GET | `/users/me/saved-hackathons` | User | Saved opportunities |
| POST | `/users/me/saved-hackathons/{hackathonId}` | User | Save opportunity |
| DELETE | `/users/me/saved-hackathons/{hackathonId}` | User | Unsave opportunity |
| POST | `/opportunities/{id}/register` | User | Submit application (`PENDING`) with optional document refs |
| POST | `/registrations/{id}/documents` | User | Attach/upload required document reference |
| PATCH | `/registrations/{id}/withdraw` | User | Withdraw application (`WITHDRAWN`) |
| GET | `/users/me/applications` | User | `My Applications` under My Activity |
| GET | `/users/me/registered-hackathons` | User | `Registered Hackathons` under My Activity |
| GET | `/users/me/certificates` | User | `My Certificates` list |
| POST | `/certificates` | User/Admin | Store/issue certificate record |
| GET | `/certificates/{id}/download` | Owner/Admin | Download certificate file/payload |
| GET | `/certificates/verify/{code}` | Public | Verify certificate authenticity by code |

## 5. Sources and discovery
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/sources` | Public | Enabled source directory |
| GET | `/sources/{id}` | Admin | Source config |
| POST | `/sources` | Admin | Add source |
| PATCH | `/sources/{id}` | Admin | Update source |
| PATCH | `/sources/{id}/enabled` | Admin | Enable/disable |
| GET | `/sources/{id}/health` | Admin | Health |
| POST | `/admin/discovery/run` | Admin | Manual discovery |
| GET | `/admin/discovery/jobs` | Admin | Job list |
| GET | `/admin/discovery/jobs/{id}` | Admin | Job detail |
| POST | `/admin/discovery/jobs/{id}/retry` | Admin | Retry |
| GET | `/admin/discovery/stats` | Admin | Stats |
| POST | `/internal/scheduler/discovery` | Internal | Scheduled discovery |
| POST | `/internal/scheduler/refresh` | Internal | Event refresh |
| POST | `/internal/scheduler/expiry` | Internal | Expiry processing |

Trigger body: `{"sourceIds":[],"force":false}`. Empty source IDs means all enabled sources. Response: `{"jobId":"uuid","status":"QUEUED","jobType":"DISCOVERY"}`.

## 6. Research and intelligence
| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/hackathons/{id}/research` | User | Queue event research |
| GET | `/hackathons/{id}/research` | Public | Reports |
| GET | `/research/{reportId}` | Public | Report |
| POST | `/research/{reportId}/retry` | User | Retry |
| GET | `/hackathons/{id}/intelligence` | Public | Combined intelligence |
| GET | `/organizations/{id}` | Public | Organization |
| GET | `/organizations/{id}/research` | Public | Organization report |
| GET | `/people/{id}` | Public | Public professional profile |
| GET | `/people/{id}/research` | Public | People research |
| GET | `/research/jobs/{jobId}` | Owner/Admin | Job status |

Research request:
```json
{
 "areas":["OFFICIAL_EVENT","ORGANIZER","SPONSORS","COLLABORATORS","JUDGES","MENTORS","JUDGING_CRITERIA","PROBLEM_STATEMENTS","RELATED_RESEARCH"],
 "depth":"DEEP"
}
```
Report shape:
```json
{
 "id":"uuid","hackathonId":"uuid","status":"PARTIAL",
 "sections":{"officialEvent":{},"organizer":{},"sponsors":[],"collaborators":[],"judges":[],"mentors":[],"judgingCriteria":[],"problemStatements":[],"relatedResearch":[]},
 "claims":[{"claim":"Hosted by Example University","informationClass":"OFFICIAL_FACT","verificationStatus":"VERIFIED_OFFICIAL","confidence":0.98,"sourceIds":["uuid"]}],
 "sources":[{"id":"uuid","title":"Official event page","url":"https://organizer.example/event","sourceType":"OFFICIAL","accessedAt":"2026-12-11T10:00:00Z"}]
}
```

## 7. Problem analysis and papers
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/problems/{id}` | Public | Problem detail |
| POST | `/problems/{id}/analyze` | User | Queue analysis |
| GET | `/problems/{id}/analysis` | Public | Analysis |
| POST | `/problems/{id}/papers/discover` | User | Queue paper discovery |
| GET | `/problems/{id}/papers` | Public | Related papers |

Analysis includes problem interpretation, target users, official requirements, constraints, judging criteria, assumptions, technical domains, risks and cited sources.

## 8. A–Z roadmap
| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/problems/{id}/roadmaps` | User | Generate roadmap |
| GET | `/roadmaps/{id}` | Owner/Admin | Retrieve |
| PATCH | `/roadmaps/{id}` | Owner | Update |
| POST | `/roadmaps/{id}/regenerate` | Owner | Regenerate |
| GET | `/users/me/roadmaps` | User | List own |

Request:
```json
{
 "teamSize":3,"availableHours":24,"skillLevel":"INTERMEDIATE",
 "preferredStack":["Java","Spring Boot","React","PostgreSQL"],
 "constraints":["Must have a working demo"],"includeCodeGuidance":true
}
```
Response: `{"roadmapId":"uuid","status":"QUEUED","jobId":"uuid"}`.

Roadmap retrieval returns `stages` ordered A–Z. Each stage: `code,title,objective,prerequisites,instructions,deliverables,acceptanceCriteria,estimatedMinutes,dependencies,endpointRefs,risks,sources`.

## 9. AI Project Lab (Adapted Roadmap & Contextual AI Mentor)
*(Adapted for the fixed frontend's AI Project Lab; multi-user team-workspace APIs are deferred.)*

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/project-lab/projects` | User | List user's AI Project Lab sessions & roadmaps |
| POST | `/project-lab/sessions` | User | Create AI Project Lab session from roadmap |
| GET | `/project-lab/sessions/{id}` | Owner | Retrieve session details |
| GET | `/project-lab/sessions/{id}/tasks` | Owner | List stage/task progress |
| PATCH | `/project-lab/sessions/{id}/tasks/{taskId}` | Owner | Update task status/notes |
| POST | `/project-lab/sessions/{id}/chat` | Owner | Contextual AI guidance (stage/task/stack) |

Mentor / Project Lab request:
```json
{"message":"Explain Spring Boot authentication implementation","currentStageCode":"Q","taskId":"uuid"}
```
Response:
```json
{"answer":"Step-by-step guidance","nextActions":[{"title":"Create AuthService","taskId":"uuid"}],"codeExamples":[],"endpointRefs":["POST /api/v1/auth/login"],"sources":[]}
```

## 10. Developer community
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/community/posts` | Public | List/search community posts |
| POST | `/community/posts` | User | Create community post |
| GET | `/community/posts/{id}` | Public | Post detail with comments & reaction counts |
| DELETE | `/community/posts/{id}` | Owner/Admin | Delete post |
| GET | `/community/posts/{id}/comments` | Public | List comments |
| POST | `/community/posts/{id}/comments` | User | Add comment |
| POST | `/community/posts/{id}/reactions` | User | Toggle/add reaction (`LIKE`, `UPVOTE`, etc.) |
| DELETE | `/community/posts/{id}/reactions` | User | Remove reaction |

## 11. Notifications and admin
| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/notifications` | User | List notifications |
| GET | `/notifications/unread-count` | User | Unread badge count |
| PATCH | `/notifications/{id}/read` | Owner | Mark notification read |
| PATCH | `/notifications/read-all` | User | Mark all notifications read |
| GET | `/notifications/preferences` | User | Get notification preferences |
| PATCH | `/notifications/preferences` | User | Update notification preferences |
| GET | `/admin/dashboard` | Admin | System metrics |
| GET | `/admin/users` | Admin | List/search users |
| PATCH | `/admin/users/{id}` | Admin | Update user role/status |
| GET | `/admin/opportunities` | Admin | Manage opportunities (`HACKATHON`/`CONFERENCE`/`COMPETITION`) |
| POST | `/admin/opportunities` | Admin | Create manual opportunity |
| PATCH | `/admin/opportunities/{id}` | Admin | Edit opportunity |
| DELETE | `/admin/opportunities/{id}` | Admin | Remove opportunity |
| PATCH | `/admin/registrations/{id}/status` | Admin | Approve/reject application (`APPROVED`/`REJECTED`) |
| GET | `/admin/review-queue` | Admin | Uncertain duplicate queue |
| POST | `/admin/review-queue/{id}/approve` | Admin | Approve duplicate merge |
| POST | `/admin/review-queue/{id}/reject` | Admin | Reject merge |
| GET | `/admin/research/jobs` | Admin | Research jobs monitor |

## 12. UI-to-endpoint mapping
| UI feature | Endpoint |
|---|---|
| Dashboard/search | `GET /opportunities` or `GET /hackathons` |
| Conferences / Competitions | `GET /conferences`, `GET /competitions` |
| 3D globe | `GET /explore/globe` |
| Globe filter options | `GET /explore/filters` |
| Marker detail | `GET /opportunities/{id}` / `GET /hackathons/{id}` |
| Add to Calendar | `GET /opportunities/{id}/calendar` |
| Personalized matches | `GET /hackathons/matches` |
| Profile & Skills | `GET/PATCH /users/me`, `/users/me/skills` |
| Apply & My Activity | `POST /opportunities/{id}/register`, `GET /users/me/applications`, `/registered-hackathons` |
| My Certificates | `GET /users/me/certificates`, `/certificates/verify/{code}` |
| Developer Community | `/community/posts*` |
| Event source panel | `GET /hackathons/{id}/sources` |
| Intelligence report | `GET /hackathons/{id}/intelligence` |
| Research action | `POST /hackathons/{id}/research` |
| Research progress | `GET /research/jobs/{jobId}` |
| Problem analysis | `POST /problems/{id}/analyze` |
| Related papers | `GET /problems/{id}/papers` |
| Generate roadmap | `POST /problems/{id}/roadmaps` |
| Roadmap view | `GET /roadmaps/{id}` |
| AI Project Lab | `/project-lab/sessions*` & `POST /project-lab/sessions/{id}/chat` |
| Notifications | `/notifications*` |
| Admin console | `/admin/users*`, `/admin/opportunities*`, `/admin/discovery/*` |

## 13. Error codes
`VALIDATION_ERROR`, `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `SOURCE_UNAVAILABLE`, `AI_PROVIDER_UNAVAILABLE`, `JOB_ALREADY_RUNNING`, `INTERNAL_ERROR`.

Use 202 for queued work, 404 missing resources, 409 conflicts, 429 rate limits and 503 temporary dependency failures. Never return JPA entities directly.
