package com.hyper_engineer.adk_demo_2.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.adk.events.Event;
import com.google.adk.sessions.*;
import com.hyper_engineer.adk_demo_2.entity.EventEntity;
import com.hyper_engineer.adk_demo_2.entity.SessionEntity;
import com.hyper_engineer.adk_demo_2.repository.EventRepository;
import com.hyper_engineer.adk_demo_2.repository.SessionRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Service
public class H2SessionService implements BaseSessionService {

    private final SessionRepository sessionRepository;
    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public H2SessionService(SessionRepository sessionRepository,
                            EventRepository eventRepository,
                            ObjectMapper objectMapper) {
        this.sessionRepository = sessionRepository;
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Single<Session> createSession(String appName, String userId, ConcurrentMap<String, Object> state, String sessionId) {
        return Single.fromCallable(() -> {
            Objects.requireNonNull(appName, "appName cannot be null");
            Objects.requireNonNull(userId, "userId cannot be null");
            String resolvedSessionId = Optional.ofNullable(sessionId)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .orElseGet(() -> UUID.randomUUID().toString());

            Map<String, Object> initialState = (state == null) ? new HashMap<>() : new HashMap<>(state);

            long nowMs = Instant.now().toEpochMilli();
            String stateJson = objectMapper.writeValueAsString(initialState);

            SessionEntity entity = new SessionEntity(resolvedSessionId, appName, userId, stateJson, nowMs);
            sessionRepository.save(entity);

            // Build a Session domain object to return (use BaseSessionService.Session builder style)
            Session session = Session.builder(resolvedSessionId)
                    .appName(appName)
                    .userId(userId)
                    .state(new java.util.concurrent.ConcurrentHashMap<>(initialState))
                    .events(new ArrayList<>())
                    .lastUpdateTime(Instant.ofEpochMilli(nowMs))
                    .build();

            return session;
        });
    }

    @Override
    public Maybe<Session> getSession(String appName, String userId, String sessionId, Optional<GetSessionConfig> config) {
        return Maybe.fromCallable(() -> {
            Objects.requireNonNull(appName, "appName cannot be null");
            Objects.requireNonNull(userId, "userId cannot be null");
            Objects.requireNonNull(sessionId, "sessionId cannot be null");

            Optional<SessionEntity> opt = sessionRepository.findById(sessionId);
            if (opt.isEmpty()) return null;

            SessionEntity se = opt.get();
            if (!appName.equals(se.getAppName()) || !userId.equals(se.getUserId())) return null;

            Map<String, Object> state = objectMapper.readValue(
                    Optional.ofNullable(se.getStateJson()).orElse("{}"),
                    Map.class
            );

            List<EventEntity> eventEntities;
            if (config != null && config.isPresent()) {
                GetSessionConfig cfg = config.get();
                if (cfg.numRecentEvents().isPresent()) {
                    int num = cfg.numRecentEvents().get();
                    List<EventEntity> all = eventRepository.findBySessionIdOrderByTimestampMsAsc(sessionId);
                    if (num >= all.size()) eventEntities = all;
                    else eventEntities = all.subList(all.size() - num, all.size());
                } else if (cfg.afterTimestamp().isPresent()) {
                    long ts = cfg.afterTimestamp().get().toEpochMilli();
                    eventEntities = eventRepository.findBySessionIdAndTimestampMsGreaterThanOrderByTimestampMsAsc(sessionId, ts);
                } else {
                    eventEntities = eventRepository.findBySessionIdOrderByTimestampMsAsc(sessionId);
                }
            } else {
                eventEntities = eventRepository.findBySessionIdOrderByTimestampMsAsc(sessionId);
            }

            List<Event> events = new ArrayList<>();
            for (EventEntity e : eventEntities) {
                Event event = objectMapper.readValue(e.getPayloadJson(), Event.class);
                events.add(event);
            }

            Session session = Session.builder(sessionId)
                    .appName(appName)
                    .userId(userId)
                    .state(new java.util.concurrent.ConcurrentHashMap<>(state))
                    .events(new ArrayList<>(events))
                    .lastUpdateTime(Instant.ofEpochMilli(se.getLastUpdateMs()))
                    .build();

            return session;
        });
    }

    @Override
    public Single<ListSessionsResponse> listSessions(String appName, String userId) {
        return Single.fromCallable(() -> {
            Objects.requireNonNull(appName, "appName cannot be null");
            Objects.requireNonNull(userId, "userId cannot be null");

            List<SessionEntity> list = sessionRepository.findByAppNameAndUserIdOrderByLastUpdateMsDesc(appName, userId);
            List<Session> sessions = list.stream()
                    .map(se -> Session.builder(se.getId())
                            .appName(se.getAppName())
                            .userId(se.getUserId())
                            .lastUpdateTime(Instant.ofEpochMilli(se.getLastUpdateMs()))
                            .build())
                    .collect(Collectors.toList());

            return ListSessionsResponse.builder().sessions(sessions).build();
        });
    }

    @Override
    public Completable deleteSession(String appName, String userId, String sessionId) {
        return Completable.fromRunnable(() -> {
            Objects.requireNonNull(appName, "appName cannot be null");
            Objects.requireNonNull(userId, "userId cannot be null");
            Objects.requireNonNull(sessionId, "sessionId cannot be null");

            // delete events first, then session
            eventRepository.deleteBySessionId(sessionId);
            sessionRepository.deleteById(sessionId);
        });
    }

    @Override
    public Single<ListEventsResponse> listEvents(String appName, String userId, String sessionId) {
        return Single.fromCallable(() -> {
            Objects.requireNonNull(appName, "appName cannot be null");
            Objects.requireNonNull(userId, "userId cannot be null");
            Objects.requireNonNull(sessionId, "sessionId cannot be null");

            Optional<SessionEntity> maybe = sessionRepository.findById(sessionId);
            if (maybe.isEmpty()) return ListEventsResponse.builder().build();

            List<EventEntity> eventEntities = eventRepository.findBySessionIdOrderByTimestampMsAsc(sessionId);
            List<Event> events = eventEntities.stream()
                    .map(e -> {
                        try {
                            return objectMapper.readValue(e.getPayloadJson(), Event.class);
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    })
                    .collect(Collectors.toList());

            return ListEventsResponse.builder().events(events).build();
        });
    }

    @Override
    @Transactional
    @SuppressWarnings("java:S3776")
    public Single<Event> appendEvent(Session session, Event event) {
        return Single.fromCallable(() -> {
            Objects.requireNonNull(session, "session cannot be null");
            Objects.requireNonNull(event, "event cannot be null");
            Objects.requireNonNull(session.appName(), "session.appName cannot be null");
            Objects.requireNonNull(session.userId(), "session.userId cannot be null");
            Objects.requireNonNull(session.id(), "session.id cannot be null");

            // Persist event
            String eventId = UUID.randomUUID().toString();
            long tsMs = event.timestamp(); // assume Event.timestamp() returns epoch millis
            String payload = objectMapper.writeValueAsString(event);
            EventEntity ee = new EventEntity(eventId, session.id(), payload, tsMs);
            eventRepository.save(ee);

            // If event has state deltas (actions), we merge into session state JSON atomically.
            Map<String, Object> currentState;
            Optional<SessionEntity> maybeSession = sessionRepository.findById(session.id());
            if (maybeSession.isPresent()) {
                SessionEntity se = maybeSession.get();
                currentState = objectMapper.readValue(Optional.ofNullable(se.getStateJson()).orElse("{}"), Map.class);
            } else {
                currentState = new HashMap<>();
            }

            // Apply state delta if present
            if (event.actions() != null && event.actions().stateDelta() != null) {
                Map<String, Object> delta = event.actions().stateDelta();
                for (Map.Entry<String, Object> e : delta.entrySet()) {
                    String key = e.getKey();
                    Object value = e.getValue();
                    if (value == com.google.adk.sessions.State.REMOVED) {
                        currentState.remove(key);
                    } else {
                        currentState.put(key, value);
                    }
                }
            }

            long nowMs = Instant.now().toEpochMilli();
            String mergedStateJson = objectMapper.writeValueAsString(currentState);

            SessionEntity sessionEntity = new SessionEntity(session.id(), session.appName(), session.userId(), mergedStateJson, nowMs);
            sessionRepository.save(sessionEntity); // upsert semantics

            return event;
        });
    }

    @Override
    public Completable closeSession(Session session) {
        return Completable.fromRunnable(() -> {
            // no-op default behavior (could set a closed flag or lastUpdate)
        });
    }
}

