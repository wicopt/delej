package mariia.ushakova.event_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import mariia.ushakova.event_service.application.mappers.EventMapper;
import mariia.ushakova.event_service.application.services.EventService;
import mariia.ushakova.event_service.infrastructure.client.UserServiceClient;
import mariia.ushakova.event_service.infrastructure.entity.EventEntity;
import mariia.ushakova.event_service.infrastructure.entity.ParticipantEntity;
import mariia.ushakova.event_service.infrastructure.repository.EventRepository;
import mariia.ushakova.event_service.infrastructure.repository.ParticipantRepository;
import mariia.ushakova.event_service.presentation.dto.request.EventCreateRequest;
import mariia.ushakova.event_service.presentation.dto.request.EventPatchRequest;
import mariia.ushakova.event_service.presentation.dto.responce.EventResponse;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock EventRepository eventRepository;
    @Mock ParticipantRepository participantRepository;
    @Mock UserServiceClient userServiceClient;
    @Spy EventMapper eventMapper;
    @InjectMocks EventService eventService;

    @Test
    void createEvent_savesEventAndAddsCreator() {
        UUID creatorId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        EventCreateRequest request = new EventCreateRequest();
        request.setEventName("Party");
        request.setIconId("1");
        // имитируем БД: при сохранении событие получает id
        when(eventRepository.save(any(EventEntity.class))).thenAnswer(call -> {
            EventEntity entity = call.getArgument(0);
            entity.setEventId(eventId);
            return entity;
        });

        EventResponse response = eventService.createEvent(request, creatorId);

        assertEquals("Party", response.getEventName());
        assertEquals(creatorId, response.getCreatorId());
        assertFalse(response.isFinished());
        ArgumentCaptor<ParticipantEntity> captor = ArgumentCaptor.forClass(ParticipantEntity.class);
        verify(participantRepository).save(captor.capture());
        assertEquals(creatorId, captor.getValue().getId().getUserId());
        assertEquals(eventId, captor.getValue().getId().getEventId());
    }

    @Test
    void getEvent_throwsWhenNotFound() {
        UUID eventId = UUID.randomUUID();
        when(eventRepository.findById(eventId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.getEvent(eventId));
    }

    @Test
    void patchEvent_updatesOnlyPassedFields() {
        UUID eventId = UUID.randomUUID();
        EventEntity entity = EventEntity.builder()
                .eventId(eventId).eventName("Old").iconId("1").build();
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(entity));
        when(eventRepository.save(entity)).thenReturn(entity);
        EventPatchRequest request = new EventPatchRequest();
        request.setEventName("New");

        EventResponse response = eventService.patchEvent(eventId, request);

        assertEquals("New", response.getEventName());
        assertEquals("1", response.getIconId());
        assertFalse(response.isFinished());
    }

    @Test
    void deleteParticipant_throwsWhenUserIsNotParticipant() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(participantRepository.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> eventService.deleteParticipant(eventId, userId));
        verify(participantRepository, never()).deleteParticipant(any(), any());
    }
}
