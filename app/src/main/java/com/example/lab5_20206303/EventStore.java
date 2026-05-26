package com.example.lab5_20206303;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EventStore {

    private static final String PREFS_NAME = "events_store";
    private static final String KEY_EVENTS = "events_json";

    private final SharedPreferences preferences;

    public EventStore(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Event> getAllEvents() {
        String raw = preferences.getString(KEY_EVENTS, "[]");
        List<Event> events = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                events.add(Event.fromJson(item));
            }
        } catch (JSONException ignored) {
            return new ArrayList<>();
        }
        return events;
    }

    public void saveAll(List<Event> events) {
        JSONArray array = new JSONArray();
        for (Event event : events) {
            try {
                array.put(event.toJson());
            } catch (JSONException ignored) {
                // Skip invalid event
            }
        }
        preferences.edit().putString(KEY_EVENTS, array.toString()).apply();
    }

    public void upsertEvent(Event event) {
        List<Event> events = getAllEvents();
        boolean updated = false;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getId().equals(event.getId())) {
                events.set(i, event);
                updated = true;
                break;
            }
        }
        if (!updated) {
            events.add(event);
        }
        saveAll(events);
    }

    public void deleteEvent(String id) {
        List<Event> events = getAllEvents();
        events.removeIf(event -> event.getId().equals(id));
        saveAll(events);
    }

    public Event getById(String id) {
        for (Event event : getAllEvents()) {
            if (event.getId().equals(id)) {
                return event;
            }
        }
        return null;
    }
}
