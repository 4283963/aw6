package reporter

import (
	"bytes"
	"encoding/json"
	"fmt"
	"log"
	"net/http"

	"factory-monitor-collector/sensor"
)

type Reporter struct {
	url    string
	client *http.Client
}

func New(url string) *Reporter {
	return &Reporter{
		url:    url,
		client: &http.Client{Timeout: 10},
	}
}

func (r *Reporter) Report(readings []sensor.SensorReading) error {
	if len(readings) == 0 {
		return nil
	}
	data, err := json.Marshal(readings)
	if err != nil {
		return fmt.Errorf("marshal readings failed: %w", err)
	}
	resp, err := r.client.Post(r.url, "application/json", bytes.NewReader(data))
	if err != nil {
		return fmt.Errorf("post failed: %w", err)
	}
	defer resp.Body.Close()
	if resp.StatusCode >= 300 {
		return fmt.Errorf("server returned status %d", resp.StatusCode)
	}
	log.Printf("[上报] %d 条数据已发送至 %s", len(readings), r.url)
	return nil
}
