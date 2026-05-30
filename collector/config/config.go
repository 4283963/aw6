package config

import (
	"encoding/json"
	"os"
	"time"
)

type Sensor struct {
	ID      string `json:"id"`
	Name    string `json:"name"`
	Zone    string `json:"zone"`
	SlaveID byte   `json:"slaveId"`
	IP      string `json:"ip"`
	Port    int    `json:"port"`
}

type Config struct {
	Sensors      []Sensor      `json:"sensors"`
	ReportURL    string        `json:"reportUrl"`
	PollInterval time.Duration `json:"pollInterval"`
}

func Load(path string) (*Config, error) {
	data, err := os.ReadFile(path)
	if err != nil {
		return nil, err
	}
	var raw struct {
		Sensors      []Sensor `json:"sensors"`
		ReportURL    string   `json:"reportUrl"`
		PollInterval string   `json:"pollInterval"`
	}
	if err := json.Unmarshal(data, &raw); err != nil {
		return nil, err
	}
	interval, err := time.ParseDuration(raw.PollInterval)
	if err != nil {
		return nil, err
	}
	return &Config{
		Sensors:      raw.Sensors,
		ReportURL:    raw.ReportURL,
		PollInterval: interval,
	}, nil
}
