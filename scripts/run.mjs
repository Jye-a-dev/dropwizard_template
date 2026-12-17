import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const ROOT = process.cwd();
const IS_WIN = process.platform === 'win32';
const MVNW = IS_WIN ? path.join(ROOT, 'mvnw.cmd') : path.join(ROOT, 'mvnw');
const JAR_PATH = path.join(ROOT, 'target-cli', 'dropwizard-template-1.0.0.jar');
const CONFIG_PATH = path.join(ROOT, 'config.yml');
const CLI_BUILD_PROP = '-Doutput.build.dir=target-cli';

function loadDotEnv() {
  const envPath = path.join(ROOT, '.env');
  if (!fs.existsSync(envPath)) {
    return;
  }
  const content = fs.readFileSync(envPath, 'utf8');
  for (const rawLine of content.split(/\r?\n/)) {
    const line = rawLine.trim();
    if (!line || line.startsWith('#')) {
      continue;
    }
    const eqIndex = line.indexOf('=');
    if (eqIndex <= 0) {
      continue;
    }
    const key = line.slice(0, eqIndex).trim();
    let value = line.slice(eqIndex + 1).trim();
    if (
      (value.startsWith('"') && value.endsWith('"')) ||
      (value.startsWith("'") && value.endsWith("'"))
    ) {
      value = value.slice(1, -1);
    }
    if (process.env[key] === undefined) {
      process.env[key] = value;
    }
  }
}

function getJavaMajorVersion(javaHome) {
  if (!javaHome) {
    return 0;
  }
  const releaseFile = path.join(javaHome, 'release');
  if (fs.existsSync(releaseFile)) {
    const text = fs.readFileSync(releaseFile, 'utf8');
    const match = text.match(/JAVA_VERSION="(\d+)(?:\.(\d+))?/);
    if (match) {
      const major = Number.parseInt(match[1], 10);
      if (major === 1 && match[2]) {
        return Number.parseInt(match[2], 10);
      }
      return major;
    }
  }
  const javaBin = path.join(javaHome, 'bin', IS_WIN ? 'java.exe' : 'java');
  if (!fs.existsSync(javaBin)) {
    return 0;
  }
  const probe = spawnSync(javaBin, ['-version'], { encoding: 'utf8' });
  const output = `${probe.stdout || ''}\n${probe.stderr || ''}`;
  const match = output.match(/version\s+"(\d+)(?:\.(\d+))?/);
  if (!match) {
    return 0;
  }
  const major = Number.parseInt(match[1], 10);
  return major === 1 && match[2] ? Number.parseInt(match[2], 10) : major;
}

function resolveJavaHome() {
  if (getJavaMajorVersion(process.env.JAVA_HOME) >= 21) {
    return process.env.JAVA_HOME;
  }

  const candidates = [];
  const home = os.homedir();
  const scanDirs = [
    path.join(home, '.jdks'),
    path.join(home, '.sdkman', 'candidates', 'java'),
    'C:\\Program Files\\Java',
    'C:\\Program Files\\Eclipse Adoptium',
    'C:\\Program Files\\Microsoft',
    'C:\\Program Files\\BellSoft',
    '/Library/Java/JavaVirtualMachines',
    '/usr/lib/jvm',
  ];

  for (const dir of scanDirs) {
    if (!fs.existsSync(dir)) {
      continue;
    }
    try {
      for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
        if (!entry.isDirectory()) {
          continue;
        }
        const full = path.join(dir, entry.name);
        candidates.push(full);
        candidates.push(path.join(full, 'Contents', 'Home'));
      }
    } catch {
      // Ignore unreadable directories
    }
  }

  for (const candidate of candidates) {
    if (getJavaMajorVersion(candidate) >= 21) {
      return candidate;
    }
  }

  return process.env.JAVA_HOME;
}

function runCommand(command, args, env) {
  const isWinBatch = IS_WIN && command.toLowerCase().endsWith('.cmd');
  const execCmd = isWinBatch ? 'cmd.exe' : command;
  const execArgs = isWinBatch ? ['/d', '/s', '/c', command, ...args] : args;
  const result = spawnSync(execCmd, execArgs, {
    cwd: ROOT,
    env,
    stdio: 'inherit',
    shell: false,
  });
  if (result.error) {
    console.error(result.error.message);
    process.exit(1);
  }
  if (result.status !== 0) {
    process.exit(result.status ?? 1);
  }
}

function runMaven(args, env) {
  runCommand(MVNW, [CLI_BUILD_PROP, ...args], env);
}

function runServer(env) {
  const javaHome = env.JAVA_HOME;
  const javaBin = javaHome
    ? path.join(javaHome, 'bin', IS_WIN ? 'java.exe' : 'java')
    : 'java';
  runCommand(javaBin, ['-jar', JAR_PATH, 'server', CONFIG_PATH], env);
}

loadDotEnv();
const javaHome = resolveJavaHome();
const env = { ...process.env };
if (javaHome) {
  env.JAVA_HOME = javaHome;
  env.PATH = `${path.join(javaHome, 'bin')}${path.delimiter}${env.PATH || ''}`;
}

const cmd = process.argv[2];

switch (cmd) {
  case 'dev':
    runMaven(['package', '-DskipTests', '-q'], env);
    runServer(env);
    break;
  case 'build':
    runMaven(['clean', 'package'], env);
    break;
  case 'start':
    if (!fs.existsSync(JAR_PATH)) {
      runMaven(['package', '-DskipTests'], env);
    }
    runServer(env);
    break;
  case 'type-check':
    runMaven(['test-compile'], env);
    break;
  case 'lint':
    runMaven(['checkstyle:check', 'spotless:check'], env);
    break;
  case 'format':
    runMaven(['spotless:apply'], env);
    break;
  case 'prepare':
    if (fs.existsSync(path.join(ROOT, '.git'))) {
      runCommand(IS_WIN ? 'npx.cmd' : 'npx', ['husky'], env);
    }
    break;
  default:
    console.error(`Unknown command: ${cmd}`);
    process.exit(1);
}
