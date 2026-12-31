ALTER TABLE beer_calendar
    ADD CONSTRAINT fk_beer_calendar_beer
    FOREIGN KEY (beer_id) REFERENCES beer (id) ON DELETE RESTRICT;
