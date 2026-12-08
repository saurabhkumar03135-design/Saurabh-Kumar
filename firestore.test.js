const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function sampleUserProfile(uid, ts) {
  return {
    userId: uid,
    username: "zylo_creator",
    displayName: "Zylo Creator",
    bio: "Purple vibes only",
    statusText: "Vibing",
    noteText: "Making Reels!",
    accountMode: "creator",
    darkMode: true,
    padhaiMode: false,
    kidsMode: false,
    mummyPapaMode: false,
    privateAccount: false,
    activityStatus: true,
    storySharing: true,
    zyloCoins: 250,
    closeFriends: ["aarav_fx"],
    restrictedUsers: [],
    blockedUsers: [],
    mutedUsers: [],
    vaultPin: "1234",
    parentPin: "0000",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any ZYLO user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(sampleUserProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("posts").get()
  );
});

test("UserProfile: owner create, partial update, cross-user denial, and bounds checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(sampleUserProfile(ALICE_UID, ts))
  );

  // Partial update on allowed mutable fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Updated purple bio",
      padhaiMode: true,
      zyloCoins: 350,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      sampleUserProfile(BOB_UID, new Date(Date.now() + 60000))
    )
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ bio: "Hacked", updatedAt: new Date(Date.now() - 1000) })
  );
});

test("Posts, SavedItems, VaultItems, Highlights: Kotlin payloads & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  // Post create (no `id` field because Kotlin uses @DocumentId)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("posts").doc("post_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_vibe",
      caption: "Purple Sunset #zylo",
      mediaType: "photo",
      filterName: "Purple Haze",
      musicTitle: "Midnight Synth",
      hashtags: ["zylo", "purple"],
      pinned: false,
      archived: false,
      trialReel: false,
      reposted: false,
      likesCount: 12,
      commentsCount: 3,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Post partial update (pin & archive)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("posts").doc("post_1").update({
      pinned: true,
      likesCount: 13,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject post with extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("posts").doc("post_2").set({
      id: "post_2",
      userId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_vibe",
      caption: "Bad",
      mediaType: "photo",
      pinned: false,
      archived: false,
      trialReel: false,
      reposted: false,
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // SavedItem
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("save_1").set({
      userId: ALICE_UID,
      postId: "post_1",
      title: "Purple Sunset",
      authorHandle: "alice_vibe",
      collectionName: "Vibes",
      createdAt: ts,
    })
  );

  // VaultItem
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vaultItems").doc("vault_1").set({
      userId: ALICE_UID,
      title: "Private Note",
      secretBody: "Secret draft lyrics",
      category: "Drafts",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // StoryHighlight
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("highlights").doc("hl_1").set({
      userId: ALICE_UID,
      title: "Goa Trip",
      storyText: "Best evening!",
      sticker: "Vibing",
      closeFriendsOnly: true,
      createdAt: ts,
    })
  );

  // List subcollections for owner succeeds, for other user fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("posts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("posts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vaultItems").get());
});

test("Conversations and Messages: parent gate & offline pending toggle", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  // Orphaned message without parent conversation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID)
      .collection("conversations").doc("chat_1")
      .collection("messages").doc("msg_1")
      .set({
        userId: ALICE_UID,
        chatId: "chat_1",
        senderName: "Alice",
        body: "Hello!",
        fromSelf: true,
        offlinePending: false,
        createdAt: ts,
      })
  );

  // Create conversation first
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("chat_1").set({
      userId: ALICE_UID,
      title: "Aarav FX",
      handle: "aarav_fx",
      threadType: "dm",
      lastMessage: "Hey!",
      memberCount: 2,
      offlineQueueCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create message after parent exists
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID)
      .collection("conversations").doc("chat_1")
      .collection("messages").doc("msg_1")
      .set({
        userId: ALICE_UID,
        chatId: "chat_1",
        senderName: "Alice",
        body: "Hey! Offline sync test",
        fromSelf: true,
        offlinePending: true,
        createdAt: ts,
      })
  );

  // Sync offline message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID)
      .collection("conversations").doc("chat_1")
      .collection("messages").doc("msg_1")
      .update({ offlinePending: false })
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID)
      .collection("conversations").doc("chat_1")
      .collection("messages").get()
  );
});
