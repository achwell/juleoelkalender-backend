ALTER TABLE beer_calendar
    ADD CONSTRAINT uq_beer_calendar_slot UNIQUE (calendar_id, calendar_day);
