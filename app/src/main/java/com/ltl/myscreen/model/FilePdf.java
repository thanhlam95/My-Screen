package com.ltl.myscreen.model;

import android.net.Uri;

import java.util.Objects;

public class FilePdf {
	private String name;
	private String path;
	private long dateAdded;
	private Uri fileUri;
	public FilePdf(String name, String path) {
		super();
		this.name = name;
		this.path = path;
	}

	public FilePdf(String name, Uri fileUri) {
		this.name = name;
		this.fileUri = fileUri;
	}

	public FilePdf(String name, String path, long dateAdded, Uri fileUri) {
		this.name = name;
		this.path = path;
		this.dateAdded = dateAdded;
		this.fileUri = fileUri;
	}

	public FilePdf() {
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}

	public long getDateAdded() {
		return dateAdded;
	}

	public void setDateAdded(int dateAdded) {
		this.dateAdded = dateAdded;
	}

	public Uri getFileUri() {
		return fileUri;
	}

	public void setFileUri(Uri fileUri) {
		this.fileUri = fileUri;
	}

	@Override
	public int hashCode() {
		return Objects.hash(name, path);
	}
}
