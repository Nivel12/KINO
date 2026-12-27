const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "nehemiahlevi8@gmail.com";
const USER_UID = "viewer_002";
const OTHER_UID = "viewer_003";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminDb(emailVerified = true) {
  return testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: emailVerified })
    .firestore();
}

function userDb(uid = USER_UID) {
  return testEnv
    .authenticatedContext(uid, { email: `${uid}@example.com`, email_verified: true })
    .firestore();
}

test("Unauthenticated users cannot read or write protected collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("catalog_videos").get());
  await assertFails(unauth.collection("analytics_events").get());
  await assertFails(unauth.collection("watch_parties").doc("ROOM12").get());
});

test("Verified admin can create and update catalog videos; spoofed or regular users cannot", async () => {
  const now = new Date(Date.now() - 1000);
  const videoPayload = {
    title: "Nairobi Nights",
    director: "Wanjiku Mwangi",
    synopsis: "An atmospheric drama set along the neon highways of East Africa.",
    streamUrl: "https://example.com/streams/nairobi.m3u8",
    genres: ["Drama"],
    year: 2026,
    durationMinutes: 18,
    maturityRating: "PG-13",
    allowOffline: true,
    published: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(adminDb(true).collection("catalog_videos").doc("nairobi_nights").set(videoPayload));
  await assertFails(adminDb(false).collection("catalog_videos").doc("spoofed").set(videoPayload));
  await assertFails(userDb().collection("catalog_videos").doc("user_vid").set({ ...videoPayload, createdBy: USER_UID }));

  // Reject insecure http:// URL
  await assertFails(
    adminDb(true).collection("catalog_videos").doc("insecure").set({
      ...videoPayload,
      streamUrl: "http://example.com/bad.mp4",
    })
  );

  // Reject shadow ghost field
  await assertFails(
    adminDb(true).collection("catalog_videos").doc("shadow").set({
      ...videoPayload,
      isVerified: true,
    })
  );

  // Signed-in viewer can list published videos only
  await assertSucceeds(userDb().collection("catalog_videos").where("published", "==", true).get());
  await assertFails(userDb().collection("catalog_videos").get());
});

test("Analytics events are append-only for users and readable only by admins", async () => {
  const now = new Date(Date.now() - 1000);
  const eventPayload = {
    userId: USER_UID,
    movieId: "sintel",
    movieTitle: "Sintel",
    eventType: "buffer",
    detail: "Rebuffer 1200ms",
    durationMs: 1200,
    createdAt: now,
  };

  await assertSucceeds(userDb().collection("analytics_events").doc("evt_1").set(eventPayload));
  await assertFails(userDb().collection("analytics_events").get());
  await assertFails(userDb().collection("analytics_events").doc("evt_1").update({ detail: "tampered" }));
  await assertSucceeds(adminDb(true).collection("analytics_events").get());
});

test("Watch Party enforces host-only playback updates and scoped message list queries", async () => {
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    userDb(USER_UID).collection("watch_parties").doc("AB12CD").set({
      hostUid: USER_UID,
      movieId: "sintel",
      movieTitle: "Sintel",
      positionMs: 0,
      playing: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Peer can read exact room doc but cannot hijack playback state
  await assertSucceeds(userDb(OTHER_UID).collection("watch_parties").doc("AB12CD").get());
  await assertFails(
    userDb(OTHER_UID).collection("watch_parties").doc("AB12CD").update({
      positionMs: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Scoped message write & query
  await assertSucceeds(
    userDb(OTHER_UID)
      .collection("watch_parties")
      .doc("AB12CD")
      .collection("messages")
      .doc("msg_1")
      .set({
        roomCode: "AB12CD",
        senderUid: OTHER_UID,
        senderName: "Guest",
        text: "Ready!",
        createdAt: now,
      })
  );
  await assertSucceeds(
    userDb(USER_UID)
      .collection("watch_parties")
      .doc("AB12CD")
      .collection("messages")
      .where("roomCode", "==", "AB12CD")
      .get()
  );
  await assertFails(
    userDb(USER_UID)
      .collection("watch_parties")
      .doc("AB12CD")
      .collection("messages")
      .get()
  );
});
