export default {
  testEnvironment: "node",
  transform: { "^.+\\.ts$": "@swc/jest" },
  setupFiles: ["<rootDir>/test/setupApprovals.ts"],
};
