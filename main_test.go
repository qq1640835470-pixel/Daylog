package main

import (
	"bytes"
	"crypto/tls"
	"fmt"
	"net/http"
	"net/http/httptest"
	"os"
	"strings"
	"testing"
	"time"
)

func TestDaily(t *testing.T) {
	t.Chdir(t.TempDir())
	os.Mkdir("Journal", 0700)
	os.Mkdir(".private", 0700)
	post := func(d, token string, code int) {
		req := httptest.NewRequest("POST", "/"+d, strings.NewReader(`{"date":"2026-12-24","notes":"今日"}`))
		req.Header.Set("Authorization", "Bearer "+token)
		w := httptest.NewRecorder()
		receiver("good")(w, req)
		if w.Code != code {
			t.Fatal(w.Code)
		}
	}
	post("2026-12-24", "bad", 403)
	post("../bad", "good", 400)
	post("2026-12-24", "good", 204)
	must(os.WriteFile("codex", []byte(`#!/bin/sh
cat >> ../messages
echo "$@" >> ../args
echo '{"type":"thread.started","thread_id":"12345678-1234-1234-1234-123456789012"}'
echo '{"type":"item.completed","item":{"type":"agent_message","text":"成功"}}'
echo '{"type":"turn.completed"}'
`), 0700))
	cwd, _ := os.Getwd()
	t.Setenv("PATH", cwd+":"+os.Getenv("PATH"))
	now := time.Date(2026, 12, 24, 21, 0, 0, 0, time.Local)
	check(now)
	if strings.Contains(read("messages"), "今日") {
		t.Fatal("too early")
	}
	check(now.Add(time.Hour))
	check(now.Add(2 * time.Hour))
	if strings.Count(read("messages"), "今日") != 1 || !strings.Contains(read("args"), "resume 12345678") || read("Journal/Latest.md") != "成功" {
		t.Fatal(read("args"))
	}
}
func TestTLS(t *testing.T) {
	t.Chdir(t.TempDir())
	os.Mkdir("Journal", 0700)
	os.Mkdir(".private", 0700)
	pair, tok := key()
	pair2, tok2 := key()
	if tok != tok2 || !bytes.Equal(pair.Certificate[0], pair2.Certificate[0]) {
		t.Fatal("key changed")
	}
	s := httptest.NewUnstartedServer(receiver(tok))
	s.TLS = &tls.Config{Certificates: []tls.Certificate{pair}}
	s.StartTLS()
	defer s.Close()
	cl := s.Client()
	cl.Transport.(*http.Transport).TLSClientConfig = &tls.Config{InsecureSkipVerify: true, VerifyConnection: func(cs tls.ConnectionState) error {
		if !bytes.Equal(cs.PeerCertificates[0].Raw, pair.Certificate[0]) {
			return fmt.Errorf("pin mismatch")
		}
		return nil
	}}
	r, _ := http.NewRequest("POST", s.URL+"/2026-12-24", strings.NewReader(`{"date":"2026-12-24"}`))
	r.Header.Set("Authorization", "Bearer "+tok)
	res, e := cl.Do(r)
	if e != nil || res.StatusCode != 204 {
		t.Fatal(e)
	}
	res.Body.Close()
}
