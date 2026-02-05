package com.nextguidance.filesexplorer.filemanager.smartfiles.fragment;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.nextguidance.filesexplorer.filemanager.smartfiles.R;
import com.nextguidance.filesexplorer.filemanager.smartfiles.adapter.FolderListAdapter;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FoldersTabFragment extends Fragment {

    private RecyclerView recyclerView;
    private FolderListAdapter adapter;
    private List<FolderModel> folderList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_videos_tab, container, false);
        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        
        adapter = new FolderListAdapter(getContext(), folderList);
        recyclerView.setAdapter(adapter);

        loadFolders();
        
        return view;
    }

    private void loadFolders() {
        folderList.clear();
        Set<String> folderPaths = new HashSet<>();
        
        Uri videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] projection = { MediaStore.Video.Media.DATA };

        Cursor cursor = getContext().getContentResolver().query(videoUri, projection, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA));
                File file = new File(path);
                String folderPath = file.getParent();
                if (folderPath != null && folderPaths.add(folderPath)) {
                    folderList.add(new FolderModel(new File(folderPath).getName(), folderPath));
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    public static class FolderModel {
        public String name;
        public String path;

        public FolderModel(String name, String path) {
            this.name = name;
            this.path = path;
        }
    }
}
