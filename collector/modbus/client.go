package modbus

import (
	"fmt"

	"github.com/goburrow/modbus"
)

type Client struct {
	handler *modbus.TCPClientHandler
	client  modbus.Client
}

func NewClient(ip string, port int, slaveID byte) (*Client, error) {
	addr := fmt.Sprintf("%s:%d", ip, port)
	handler := modbus.NewTCPClientHandler(addr)
	handler.SlaveId = slaveID
	if err := handler.Connect(); err != nil {
		return nil, fmt.Errorf("connect to %s failed: %w", addr, err)
	}
	client := modbus.NewClient(handler)
	return &Client{
		handler: handler,
		client:  client,
	}, nil
}

type Reading struct {
	Temperature float64
	Humidity    float64
}

func (c *Client) ReadTemperatureHumidity() (*Reading, error) {
	results, err := c.client.ReadHoldingRegisters(0, 4)
	if err != nil {
		return nil, fmt.Errorf("read holding registers failed: %w", err)
	}
	tempRaw := int16(results[0])<<8 | int16(results[1])
	humiRaw := int16(results[2])<<8 | int16(results[3])
	return &Reading{
		Temperature: float64(tempRaw) / 10.0,
		Humidity:    float64(humiRaw) / 10.0,
	}, nil
}

func (c *Client) Close() {
	c.handler.Close()
}
