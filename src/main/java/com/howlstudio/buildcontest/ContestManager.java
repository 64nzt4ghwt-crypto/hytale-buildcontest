package com.howlstudio.buildcontest;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class ContestManager {
    private String theme=null; private boolean voting=false;
    private final Map<String,String> entries=new LinkedHashMap<>(); // player → description
    private final Map<String,Set<String>> votes=new ConcurrentHashMap<>(); // player → set of voters
    private void broadcast(String msg){try{for(PlayerRef p:Universe.get().getPlayers())p.sendMessage(Message.raw(msg));}catch(Exception e){}}
    public AbstractPlayerCommand getContestCommand(){
        return new AbstractPlayerCommand("contest","[Admin] Build contest. /contest start <theme> | vote | end | status"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",2); String sub=args.length>0?args[0].toLowerCase():"status";
                switch(sub){
                    case"start"->{if(args.length<2){playerRef.sendMessage(Message.raw("Usage: /contest start <theme>"));break;}theme=args[1];entries.clear();votes.clear();voting=false;broadcast("§6[BuildContest] New build contest! Theme: §e\""+theme+"\"§r | Submit your build description with /submit <description>");}
                    case"vote"->{if(theme==null){playerRef.sendMessage(Message.raw("[Contest] No active contest."));break;}voting=true;broadcast("§6[BuildContest] Voting is now OPEN! Use §e/cvote <player>§r to vote for your favorite build.");broadcast("[Contest] Entries: "+String.join(", ",entries.keySet()));}
                    case"end"->{
                        if(theme==null){playerRef.sendMessage(Message.raw("[Contest] No active contest."));break;}
                        broadcast("§6=== BuildContest Results (theme: "+theme+") ===");
                        entries.entrySet().stream().sorted((a,b)->votes.getOrDefault(b.getKey(),Set.of()).size()-votes.getOrDefault(a.getKey(),Set.of()).size())
                            .forEach(e->broadcast("  §e"+e.getKey()+"§r: "+votes.getOrDefault(e.getKey(),Set.of()).size()+" votes — "+e.getValue()));
                        theme=null;entries.clear();votes.clear();voting=false;
                    }
                    case"status"->{if(theme==null){playerRef.sendMessage(Message.raw("[Contest] No active contest."));break;}playerRef.sendMessage(Message.raw("[Contest] Theme: §e"+theme+"§r | Entries: "+entries.size()+" | Voting: "+(voting?"§aOPEN":"§cCLOSED")));}
                    default->playerRef.sendMessage(Message.raw("Usage: /contest start|vote|end|status"));
                }
            }
        };
    }
    public AbstractPlayerCommand getSubmitCommand(){
        return new AbstractPlayerCommand("submit","Submit your build to the contest. /submit <description>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                if(theme==null){playerRef.sendMessage(Message.raw("[Contest] No active contest."));return;}
                if(voting){playerRef.sendMessage(Message.raw("[Contest] Voting is open — submissions closed."));return;}
                String desc=ctx.getInputString().trim();if(desc.isEmpty()){playerRef.sendMessage(Message.raw("Usage: /submit <description>"));return;}
                entries.put(playerRef.getUsername(),desc);votes.put(playerRef.getUsername(),ConcurrentHashMap.newKeySet());
                playerRef.sendMessage(Message.raw("[Contest] Submitted! §e\""+desc+"\""));
                broadcast("[Contest] §e"+playerRef.getUsername()+"§r submitted an entry! ("+entries.size()+" total)");
            }
        };
    }
    public AbstractPlayerCommand getVoteContestCommand(){
        return new AbstractPlayerCommand("cvote","Vote for a build. /cvote <player>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                if(!voting){playerRef.sendMessage(Message.raw("[Contest] Voting is not open."));return;}
                String target=ctx.getInputString().trim();if(target.isEmpty()){playerRef.sendMessage(Message.raw("Usage: /cvote <player>"));return;}
                if(!entries.containsKey(target)){playerRef.sendMessage(Message.raw("[Contest] No entry from: "+target));return;}
                if(target.equals(playerRef.getUsername())){playerRef.sendMessage(Message.raw("[Contest] Can't vote for yourself!"));return;}
                for(Set<String> vs:votes.values())vs.remove(playerRef.getUsername()); // remove old vote
                votes.get(target).add(playerRef.getUsername());
                playerRef.sendMessage(Message.raw("[Contest] Voted for §e"+target+"§r ("+votes.get(target).size()+" total)"));
            }
        };
    }
}
