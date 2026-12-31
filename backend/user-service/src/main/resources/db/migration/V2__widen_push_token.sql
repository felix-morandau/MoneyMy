-- Push tokens are opaque and providers set no fixed length, so 255 characters can reject valid devices.
ALTER TABLE devices ALTER COLUMN push_token TYPE VARCHAR(4096);
