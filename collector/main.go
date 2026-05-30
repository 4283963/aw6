package main

import (
	"flag"
	"log"
	"os"
	"os/signal"
	"syscall"
	"time"

	"factory-monitor-collector/config"
	"factory-monitor-collector/reporter"
	"factory-monitor-collector/sensor"
)

func main() {
	configPath := flag.String("config", "config.json", "path to config file")
	flag.Parse()

	cfg, err := config.Load(*configPath)
	if err != nil {
		log.Fatalf("load config failed: %v", err)
	}

	log.Printf("loaded %d sensors, reportUrl=%s, pollInterval=%s", len(cfg.Sensors), cfg.ReportURL, cfg.PollInterval)

	rep := reporter.New(cfg.ReportURL)

	stop := make(chan os.Signal, 1)
	signal.Notify(stop, syscall.SIGINT, syscall.SIGTERM)

	ticker := time.NewTicker(cfg.PollInterval)
	defer ticker.Stop()

	log.Println("collector started")
	collectAndReport(cfg, rep)

	for {
		select {
		case <-ticker.C:
			collectAndReport(cfg, rep)
		case sig := <-stop:
			log.Printf("received signal %v, shutting down...", sig)
			return
		}
	}
}

func collectAndReport(cfg *config.Config, rep *reporter.Reporter) {
	readings := sensor.BatchCollect(cfg.Sensors)
	if len(readings) == 0 {
		log.Println("no readings collected, skip report")
		return
	}
	if err := rep.Report(readings); err != nil {
		log.Printf("report failed: %v", err)
	}
}
