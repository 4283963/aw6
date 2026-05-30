package sensor

import (
	"fmt"
	"log"
	"time"

	"factory-monitor-collector/config"
	"factory-monitor-collector/modbus"
)

type SensorReading struct {
	SensorID    string  `json:"sensorId"`
	SensorName  string  `json:"sensorName"`
	Zone        string  `json:"zone"`
	Temperature float64 `json:"temperature"`
	Humidity    float64 `json:"humidity"`
	Timestamp   int64   `json:"timestamp"`
}

func BatchCollect(sensors []config.Sensor) []SensorReading {
	var readings []SensorReading
	now := time.Now().UnixMilli()
	for _, s := range sensors {
		client, err := modbus.NewClient(s.IP, s.Port, s.SlaveID)
		if err != nil {
			log.Printf("sensor %s (%s:%d): connect failed: %v", s.ID, s.IP, s.Port, err)
			continue
		}
		reading, err := client.ReadTemperatureHumidity()
		client.Close()
		if err != nil {
			log.Printf("sensor %s (%s:%d): read failed: %v", s.ID, s.IP, s.Port, err)
			continue
		}
		readings = append(readings, SensorReading{
			SensorID:    s.ID,
			SensorName:  s.Name,
			Zone:        s.Zone,
			Temperature: reading.Temperature,
			Humidity:    reading.Humidity,
			Timestamp:   now,
		})
		fmt.Printf("[采集] %s/%s temp=%.1f°C humi=%.1f%%\n", s.Zone, s.Name, reading.Temperature, reading.Humidity)
	}
	return readings
}
