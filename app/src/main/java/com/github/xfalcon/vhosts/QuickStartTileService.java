package com.github.xfalcon.vhosts;

import android.annotation.TargetApi;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import com.github.xfalcon.vhosts.vservice.VhostsService;

@TargetApi(Build.VERSION_CODES.N)
public class QuickStartTileService extends TileService {

    @Override
    public void onClick() {
        Tile tile = getQsTile();
        if (tile == null) return;
        if (VhostsService.isRunning()) {
            tile.setState(Tile.STATE_INACTIVE);
            VhostsService.stopVService(getApplicationContext());
        } else {
            tile.setState(Tile.STATE_ACTIVE);
            VhostsService.startVService(getApplicationContext(), 1);
        }
        tile.updateTile();
    }

    @Override
    public void onStartListening() {
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(VhostsService.isRunning() ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}