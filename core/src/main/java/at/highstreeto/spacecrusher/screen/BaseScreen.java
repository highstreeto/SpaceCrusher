package at.highstreeto.spacecrusher.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Erweriterung des libGDX-Screen um nuetzliche Refernzen
 * 
 * @author Martin
 * 
 */
public abstract class BaseScreen implements Screen {
	private Game game;
	private AssetManager manager;
	private SpriteBatch spriteBatch;

	public BaseScreen(Game game, AssetManager manager, SpriteBatch spriteBatch) {
		this.game = game;
		this.manager = manager;
		this.spriteBatch = spriteBatch;
	}

	public Game getGame() {
		return game;
	}

	public void setGame(Game game) {
		this.game = game;
	}

	public AssetManager getManager() {
		return manager;
	}

	public void setManager(AssetManager manager) {
		this.manager = manager;
	}

	public SpriteBatch getSpriteBatch() {
		return spriteBatch;
	}

	public void setSpriteBatch(SpriteBatch spriteBatch) {
		this.spriteBatch = spriteBatch;
	}
}
