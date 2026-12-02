package com.pavel.meteorcommands;

import com.pavel.meteorcommands.modules.OllamaBot;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class MeteorCommands extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("ChatBot");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Meteor Commands");

        // Modules
        Modules.get().add(new OllamaBot());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.pavel.meteorcommands";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("pavel", "meteor-commands");
    }
}
