package com.howlstudio.buildcontest;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
public final class BuildContestPlugin extends JavaPlugin {
    public BuildContestPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[BuildContest] Loading...");
        ContestManager mgr=new ContestManager();
        CommandManager.get().register(mgr.getContestCommand());
        CommandManager.get().register(mgr.getSubmitCommand());
        CommandManager.get().register(mgr.getVoteContestCommand());
        System.out.println("[BuildContest] Ready.");
    }
    @Override protected void shutdown(){System.out.println("[BuildContest] Stopped.");}
}
